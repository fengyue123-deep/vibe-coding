package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.PaperGroupSaveDTO;
import com.smart.campus.admin.entity.dto.PaperQuestionSaveDTO;
import com.smart.campus.admin.entity.dto.PaperSaveDTO;
import com.smart.campus.admin.entity.dto.PaperStatusDTO;
import com.smart.campus.admin.entity.vo.PaperGroupVO;
import com.smart.campus.admin.entity.vo.PaperInfoVO;
import com.smart.campus.admin.entity.vo.PaperQuestionVO;
import com.smart.campus.admin.entity.vo.QuestionOptionVO;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.PaperInfoQuery;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperQuestionService;
import com.smart.campus.service.QuestionInfoService;
import com.smart.campus.service.QuestionOptionService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 试卷管理业务编排
 * 负责试卷主体的维护、卷内题目（按分组）的事务重建、总分/题数统计，以及详情预览数据组装。
 * 卷内题目通过 paper_question.group_name 实现大题分组，sort_order 记录卷内全局顺序，question_no 为组内题号。
 */
@Service
public class PaperInfoAdminBiz {

    /**
     * 试卷类型：课后习题
     */
    private static final int PAPER_TYPE_HOMEWORK = 1;

    /**
     * 试卷类型：考试试卷
     */
    private static final int PAPER_TYPE_EXAM = 2;

    /**
     * 单个分值上限
     */
    private static final BigDecimal MAX_QUESTION_SCORE = new BigDecimal("999.99");

    /**
     * 卷内总分上限
     */
    private static final BigDecimal MAX_TOTAL_SCORE = new BigDecimal("9999.99");

    /**
     * 未分组兜底名称
     */
    private static final String DEFAULT_GROUP_NAME = "未分组";

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private PaperQuestionService paperQuestionService;

    @Resource
    private QuestionInfoService questionInfoService;

    @Resource
    private QuestionOptionService questionOptionService;

    @Resource
    private SysUserService sysUserService;

    /**
     * 分页查询试卷列表
     */
    public PaginationResultVo<PaperInfoVO> loadDataList(PaperInfoQuery query) {
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("create_time desc");
        }
        PaginationResultVo<PaperInfo> page = paperInfoService.findListByPage(query);
        Map<Long, String> creatorNameMap = loadCreatorNameMap(page.getList());
        List<PaperInfoVO> voList = page.getList().stream()
                .map(po -> convert(po, creatorNameMap.get(po.getCreatorId())))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 试卷详情（含分组题目与选项，供左侧回显与右侧预览）
     */
    public PaperInfoVO detail(String paperId) throws BusinessException {
        PaperInfo po = requirePaper(paperId);
        String creatorName = null;
        if (po.getCreatorId() != null) {
            SysUser creator = sysUserService.getByUserId(po.getCreatorId());
            creatorName = creator == null ? null : creator.getRealName();
        }
        PaperInfoVO vo = convert(po, creatorName);
        vo.setGroups(loadGroups(po.getPaperId()));
        return vo;
    }

    /**
     * 新增试卷
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(PaperSaveDTO dto) throws BusinessException {
        validateAndNormalize(dto);
        Date now = new Date();

        PaperInfo bean = new PaperInfo();
        BeanUtils.copyProperties(dto, bean, "groups", "paperId");
        bean.setPaperId(newId());
        bean.setCreatorId(AdminLoginContext.getUserId());
        bean.setTotalScore(sumScore(dto.getGroups()));
        bean.setQuestionCount(countQuestions(dto.getGroups()));
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        paperInfoService.add(bean);

        savePaperQuestions(bean.getPaperId(), dto.getGroups(), now);
    }

    /**
     * 修改试卷（卷内题目整体重建）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(PaperSaveDTO dto) throws BusinessException {
        PaperInfo exist = requirePaper(dto.getPaperId());
        validateAndNormalize(dto);

        PaperInfo bean = new PaperInfo();
        BeanUtils.copyProperties(dto, bean, "groups", "paperId");
        bean.setTotalScore(sumScore(dto.getGroups()));
        bean.setQuestionCount(countQuestions(dto.getGroups()));
        bean.setUpdateTime(new Date());
        paperInfoService.updateByPaperId(bean, exist.getPaperId());

        // 分组、题目、分值、顺序均可能变化，统一删除后按新提交顺序重建
        paperQuestionService.deleteByPaperId(exist.getPaperId());
        savePaperQuestions(exist.getPaperId(), dto.getGroups(), new Date());
    }

    /**
     * 删除试卷（卷内题目一并清理）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(String paperId) throws BusinessException {
        PaperInfo exist = requirePaper(paperId);
        paperQuestionService.deleteByPaperId(exist.getPaperId());
        paperInfoService.deleteByPaperId(exist.getPaperId());
    }

    /**
     * 修改试卷状态（列表内启用 / 禁用）
     */
    public void updateStatus(PaperStatusDTO dto) throws BusinessException {
        PaperInfo exist = requirePaper(dto.getPaperId());
        Integer status = dto.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }
        PaperInfo bean = new PaperInfo();
        bean.setStatus(status);
        bean.setUpdateTime(new Date());
        paperInfoService.updateByPaperId(bean, exist.getPaperId());
    }

    /**
     * 校验并归一化试卷入参：
     * - 试卷名称 / 类型 / 状态 / 时长 / 及格分合法；
     * - 至少一个分组，分组名称不重复，每组至少一道题；
     * - 题目存在且全卷不重复，单题分值合法；
     * - 考试试卷校验及格分不超过总分。
     */
    private void validateAndNormalize(PaperSaveDTO dto) throws BusinessException {
        dto.setPaperName(dto.getPaperName() == null ? null : dto.getPaperName().trim());
        if (!StringUtils.hasText(dto.getPaperName())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷名称不能为空");
        }
        if (dto.getPaperName().length() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷名称最多 200 个字符");
        }
        Integer paperType = dto.getPaperType();
        if (paperType == null
                || (paperType != PAPER_TYPE_HOMEWORK && paperType != PAPER_TYPE_EXAM)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷类型不正确");
        }
        dto.setDescription(trim(dto.getDescription()));
        if (dto.getDescription() != null && dto.getDescription().length() > 1000) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷说明最多 1000 个字符");
        }
        if (dto.getStatus() == null) {
            dto.setStatus(1);
        }
        if (dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }

        // 课后习题不使用考试时长与及格分
        if (paperType == PAPER_TYPE_EXAM) {
            dto.setDuration(dto.getDuration() == null ? 0 : dto.getDuration());
            if (dto.getDuration() < 0) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试时长不能小于 0");
            }
            dto.setPassScore(dto.getPassScore() == null ? BigDecimal.ZERO : dto.getPassScore());
            if (dto.getPassScore().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "及格分不能小于 0");
            }
        } else {
            dto.setDuration(0);
            dto.setPassScore(BigDecimal.ZERO);
        }

        List<PaperGroupSaveDTO> groups = dto.getGroups();
        if (groups == null || groups.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请至少添加一个题目分组");
        }

        Set<String> groupNames = new HashSet<>();
        Set<String> questionIds = new HashSet<>();
        for (PaperGroupSaveDTO group : groups) {
            if (group == null) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目分组不能为空");
            }
            String groupName = group.getGroupName() == null ? null : group.getGroupName().trim();
            if (!StringUtils.hasText(groupName)) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分组名称不能为空");
            }
            if (groupName.length() > 100) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分组名称最多 100 个字符");
            }
            if (!groupNames.add(groupName)) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分组名称“" + groupName + "”重复");
            }
            group.setGroupName(groupName);

            List<PaperQuestionSaveDTO> questions = group.getQuestions();
            if (questions == null || questions.isEmpty()) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分组“" + groupName + "”至少需要一道题目");
            }
            for (PaperQuestionSaveDTO question : questions) {
                if (question == null || !StringUtils.hasText(question.getQuestionId())) {
                    throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目ID不能为空");
                }
                if (!questionIds.add(question.getQuestionId())) {
                    throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷中存在重复题目");
                }
                if (question.getScore() == null || question.getScore().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目分值必须大于 0");
                }
                if (question.getScore().compareTo(MAX_QUESTION_SCORE) > 0) {
                    throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "单题分值不能超过 " + MAX_QUESTION_SCORE);
                }
            }
        }

        // 批量校验题目存在性，避免循环单查
        List<QuestionInfo> existQuestions = questionInfoService.findListByQuestionIds(new ArrayList<>(questionIds));
        if (existQuestions.size() != questionIds.size()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷中存在无效题目，请刷新后重试");
        }

        BigDecimal totalScore = sumScore(groups);
        if (totalScore.compareTo(MAX_TOTAL_SCORE) > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷总分不能超过 " + MAX_TOTAL_SCORE);
        }
        if (paperType == PAPER_TYPE_EXAM && dto.getPassScore().compareTo(totalScore) > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "及格分不能大于试卷总分");
        }
    }

    /**
     * 按分组顺序重建卷内题目：sortOrder 全卷递增，questionNo 组内递增
     */
    private void savePaperQuestions(String paperId, List<PaperGroupSaveDTO> groups, Date now) {
        List<PaperQuestion> beans = new ArrayList<>();
        int sortOrder = 0;
        for (PaperGroupSaveDTO group : groups) {
            int questionNo = 0;
            for (PaperQuestionSaveDTO question : group.getQuestions()) {
                PaperQuestion bean = new PaperQuestion();
                bean.setPaperQuestionId(newId());
                bean.setPaperId(paperId);
                bean.setQuestionId(question.getQuestionId());
                bean.setQuestionNo(++questionNo);
                bean.setScore(question.getScore());
                bean.setSortOrder(++sortOrder);
                bean.setGroupName(group.getGroupName());
                bean.setCreateTime(now);
                beans.add(bean);
            }
        }
        if (!beans.isEmpty()) {
            paperQuestionService.addBatch(beans);
        }
    }

    /**
     * 组装试卷分组题目：按 group_name 归组，组内按提交顺序，题目信息与选项批量补全
     */
    private List<PaperGroupVO> loadGroups(String paperId) {
        PaperQuestionQuery query = new PaperQuestionQuery();
        query.setPaperId(paperId);
        query.setOrderBy("sort_order asc, question_no asc");
        List<PaperQuestion> rows = paperQuestionService.findListByParam(query);
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> questionIds = rows.stream()
                .map(PaperQuestion::getQuestionId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, QuestionInfo> questionMap = questionInfoService.findListByQuestionIds(questionIds).stream()
                .collect(Collectors.toMap(QuestionInfo::getQuestionId, item -> item, (a, b) -> a));
        Map<String, List<QuestionOption>> optionMap = questionOptionService.findListByQuestionIds(questionIds).stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        Map<String, PaperGroupVO> groupMap = new LinkedHashMap<>();
        for (PaperQuestion row : rows) {
            String groupName = StringUtils.hasText(row.getGroupName()) ? row.getGroupName() : DEFAULT_GROUP_NAME;
            PaperGroupVO group = groupMap.computeIfAbsent(groupName, name -> {
                PaperGroupVO vo = new PaperGroupVO();
                vo.setGroupName(name);
                vo.setQuestions(new ArrayList<>());
                return vo;
            });
            group.getQuestions().add(convertQuestion(row, questionMap.get(row.getQuestionId()), optionMap));
        }
        return new ArrayList<>(groupMap.values());
    }

    private PaperQuestionVO convertQuestion(PaperQuestion row, QuestionInfo question, Map<String, List<QuestionOption>> optionMap) {
        PaperQuestionVO vo = new PaperQuestionVO();
        vo.setPaperQuestionId(row.getPaperQuestionId());
        vo.setQuestionId(row.getQuestionId());
        vo.setQuestionNo(row.getQuestionNo());
        vo.setScore(row.getScore());
        vo.setSortOrder(row.getSortOrder());
        vo.setGroupName(row.getGroupName());
        if (question != null) {
            vo.setQuestionType(question.getQuestionType());
            vo.setQuestionContent(question.getQuestionContent());
            vo.setAnswer(question.getAnswer());
            vo.setAnalysis(question.getAnalysis());
            vo.setDifficulty(question.getDifficulty());
            vo.setDefaultScore(question.getDefaultScore());
            vo.setKnowledgePoint(question.getKnowledgePoint());
        }
        List<QuestionOption> options = optionMap.get(row.getQuestionId());
        List<QuestionOptionVO> optionVOList = new ArrayList<>();
        if (options != null) {
            for (QuestionOption option : options) {
                QuestionOptionVO optionVO = new QuestionOptionVO();
                BeanUtils.copyProperties(option, optionVO);
                optionVOList.add(optionVO);
            }
        }
        vo.setOptions(optionVOList);
        return vo;
    }

    private BigDecimal sumScore(List<PaperGroupSaveDTO> groups) {
        BigDecimal total = BigDecimal.ZERO;
        for (PaperGroupSaveDTO group : groups) {
            if (group.getQuestions() == null) {
                continue;
            }
            for (PaperQuestionSaveDTO question : group.getQuestions()) {
                if (question.getScore() != null) {
                    total = total.add(question.getScore());
                }
            }
        }
        return total;
    }

    private int countQuestions(List<PaperGroupSaveDTO> groups) {
        int count = 0;
        for (PaperGroupSaveDTO group : groups) {
            if (group.getQuestions() != null) {
                count += group.getQuestions().size();
            }
        }
        return count;
    }

    /**
     * 创建人ID → 姓名 映射（当前页批量查询，避免 N+1）
     */
    private Map<Long, String> loadCreatorNameMap(List<PaperInfo> list) {
        Set<Long> userIds = list.stream()
                .map(PaperInfo::getCreatorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> map = new HashMap<>();
        if (userIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(userIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    private PaperInfo requirePaper(String paperId) throws BusinessException {
        if (!StringUtils.hasText(paperId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷ID不能为空");
        }
        PaperInfo po = paperInfoService.getByPaperId(paperId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "试卷不存在");
        }
        return po;
    }

    private PaperInfoVO convert(PaperInfo po, String creatorName) {
        PaperInfoVO vo = new PaperInfoVO();
        BeanUtils.copyProperties(po, vo);
        vo.setCreatorName(creatorName);
        return vo;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

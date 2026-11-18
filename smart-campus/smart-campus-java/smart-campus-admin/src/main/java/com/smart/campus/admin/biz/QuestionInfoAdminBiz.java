package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.QuestionOptionSaveDTO;
import com.smart.campus.admin.entity.dto.QuestionSaveDTO;
import com.smart.campus.admin.entity.vo.QuestionInfoVO;
import com.smart.campus.admin.entity.vo.QuestionOptionVO;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.QuestionInfoQuery;
import com.smart.campus.entity.query.QuestionOptionQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 习题管理业务编排
 * 负责题目与选项的事务写入、客观题答案生成、题型校验、PO 转 VO。
 */
@Service
public class QuestionInfoAdminBiz {

    /**
     * 题目类型：单选题
     */
    private static final int TYPE_SINGLE = 1;

    /**
     * 题目类型：多选题
     */
    private static final int TYPE_MULTI = 2;

    /**
     * 题目类型：判断题
     */
    private static final int TYPE_JUDGE = 3;

    /**
     * 题目类型：简答题
     */
    private static final int TYPE_SHORT = 4;

    /**
     * 选项上限（A-Z）
     */
    private static final int MAX_OPTIONS = 26;

    /**
     * 默认分值
     */
    private static final BigDecimal DEFAULT_SCORE = new BigDecimal("5.00");

    /**
     * 判断题答案：正确
     */
    private static final String JUDGE_TRUE = "正确";

    /**
     * 判断题答案：错误
     */
    private static final String JUDGE_FALSE = "错误";

    @Resource
    private QuestionInfoService questionInfoService;

    @Resource
    private QuestionOptionService questionOptionService;

    @Resource
    private SysUserService sysUserService;

    /**
     * 分页查询题目列表
     */
    public PaginationResultVo<QuestionInfoVO> loadDataList(QuestionInfoQuery query) {
        // 默认按创建时间倒序，题目无需手动排序
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("create_time desc");
        }
        PaginationResultVo<QuestionInfo> page = questionInfoService.findListByPage(query);
        Map<Long, String> creatorNameMap = loadCreatorNameMap(page.getList());
        List<QuestionInfoVO> voList = page.getList().stream()
                .map(po -> convert(po, creatorNameMap.get(po.getCreatorId())))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 题目详情（含选项）
     */
    public QuestionInfoVO detail(String questionId) throws BusinessException {
        QuestionInfo po = requireQuestion(questionId);
        String creatorName = null;
        if (po.getCreatorId() != null) {
            SysUser creator = sysUserService.getByUserId(po.getCreatorId());
            creatorName = creator == null ? null : creator.getRealName();
        }
        QuestionInfoVO vo = convert(po, creatorName);
        vo.setOptions(loadOptions(po.getQuestionId()));
        return vo;
    }

    /**
     * 批量查询题目详情（含选项），供试卷组卷选题一次拉取完整数据
     */
    public List<QuestionInfoVO> detailList(List<String> questionIds) throws BusinessException {
        if (questionIds == null || questionIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> ids = questionIds.stream()
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        if (ids.size() > 200) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "一次最多查询 200 道题目");
        }
        Map<String, QuestionInfo> questionMap = questionInfoService.findListByQuestionIds(ids).stream()
                .collect(Collectors.toMap(QuestionInfo::getQuestionId, item -> item, (a, b) -> a));
        Map<String, List<QuestionOption>> optionMap = questionOptionService.findListByQuestionIds(ids).stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        List<QuestionInfoVO> result = new ArrayList<>();
        for (String id : ids) {
            QuestionInfo po = questionMap.get(id);
            if (po == null) {
                continue;
            }
            QuestionInfoVO vo = convert(po, null);
            List<QuestionOption> options = optionMap.get(id);
            List<QuestionOptionVO> optionVOList = new ArrayList<>();
            if (options != null) {
                for (QuestionOption option : options) {
                    QuestionOptionVO optionVO = new QuestionOptionVO();
                    BeanUtils.copyProperties(option, optionVO);
                    optionVOList.add(optionVO);
                }
            }
            vo.setOptions(optionVOList);
            result.add(vo);
        }
        return result;
    }

    /**
     * 新增题目
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(QuestionSaveDTO dto) throws BusinessException {
        validateAndNormalize(dto);

        QuestionInfo bean = new QuestionInfo();
        BeanUtils.copyProperties(dto, bean, "options", "questionId");
        bean.setQuestionId(newId());
        bean.setCreatorId(AdminLoginContext.getUserId());
        if (bean.getDifficulty() == null) {
            bean.setDifficulty(2);
        }
        if (bean.getDefaultScore() == null) {
            bean.setDefaultScore(DEFAULT_SCORE);
        }
        if (bean.getStatus() == null) {
            bean.setStatus(1);
        }
        if (bean.getSortOrder() == null) {
            bean.setSortOrder(nextSortOrder());
        }
        Date now = new Date();
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        questionInfoService.add(bean);

        saveOptions(bean.getQuestionId(), dto.getOptions());
    }

    /**
     * 修改题目（选项整体重建）
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(QuestionSaveDTO dto) throws BusinessException {
        QuestionInfo exist = requireQuestion(dto.getQuestionId());
        validateAndNormalize(dto);

        QuestionInfo bean = new QuestionInfo();
        BeanUtils.copyProperties(dto, bean, "options", "questionId");
        bean.setUpdateTime(new Date());
        questionInfoService.updateByQuestionId(bean, exist.getQuestionId());

        // 选项内容可能增删改，统一删除后按新提交顺序重建
        questionOptionService.deleteByQuestionId(exist.getQuestionId());
        saveOptions(exist.getQuestionId(), dto.getOptions());
    }

    /**
     * 删除题目（选项一并清理）
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(String questionId) throws BusinessException {
        QuestionInfo exist = requireQuestion(questionId);
        questionOptionService.deleteByQuestionId(exist.getQuestionId());
        questionInfoService.deleteByQuestionId(exist.getQuestionId());
    }

    /**
     * 题型校验与答案归一化：
     * - 单选 / 多选：校验选项数量与正确项，答案由正确选项标识自动生成；
     * - 判断：答案只能为"正确/错误"，不保存选项；
     * - 简答：参考答案必填，不保存选项。
     */
    private void validateAndNormalize(QuestionSaveDTO dto) throws BusinessException {
        Integer type = dto.getQuestionType();
        if (type == null || type < TYPE_SINGLE || type > TYPE_SHORT) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目类型不正确");
        }
        dto.setQuestionContent(dto.getQuestionContent().trim());
        dto.setAnalysis(trim(dto.getAnalysis()));
        dto.setKnowledgePoint(trim(dto.getKnowledgePoint()));
        if (dto.getKnowledgePoint() != null && dto.getKnowledgePoint().length() > 255) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "知识点最多 255 个字符");
        }
        if (dto.getDifficulty() != null
                && (dto.getDifficulty() < 1 || dto.getDifficulty() > 3)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "难度值不正确");
        }
        if (dto.getDefaultScore() != null
                && dto.getDefaultScore().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "默认分值必须大于 0");
        }
        if (dto.getStatus() != null && dto.getStatus() != 0 && dto.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "状态值不正确");
        }

        if (type == TYPE_SINGLE || type == TYPE_MULTI) {
            dto.setAnswer(buildObjectiveAnswer(type, dto.getOptions()));
            return;
        }

        // 判断 / 简答不使用选项，忽略前端传入的残留选项
        dto.setOptions(null);
        if (type == TYPE_JUDGE) {
            String answer = trim(dto.getAnswer());
            if (!JUDGE_TRUE.equals(answer) && !JUDGE_FALSE.equals(answer)) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "判断题答案只能为“正确”或“错误”");
            }
            dto.setAnswer(answer);
            return;
        }

        if (!StringUtils.hasText(dto.getAnswer())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请填写参考答案");
        }
        dto.setAnswer(dto.getAnswer().trim());
    }

    /**
     * 校验选项并生成客观题标准答案（如 A 或 A,C）
     */
    private String buildObjectiveAnswer(Integer type, List<QuestionOptionSaveDTO> options)
            throws BusinessException {
        if (options == null || options.size() < 2) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请至少填写两个选项");
        }
        if (options.size() > MAX_OPTIONS) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "选项数量不能超过 " + MAX_OPTIONS + " 个");
        }

        List<String> correctLabels = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            QuestionOptionSaveDTO option = options.get(i);
            if (option == null || !StringUtils.hasText(option.getOptionContent())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "第 " + (i + 1) + " 个选项内容不能为空");
            }
            String content = option.getOptionContent().trim();
            if (content.length() > 1000) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "第 " + (i + 1) + " 个选项内容最多 1000 个字符");
            }
            option.setOptionContent(content);
            boolean correct = Integer.valueOf(1).equals(option.getIsCorrect());
            option.setIsCorrect(correct ? 1 : 0);
            if (correct) {
                correctLabels.add(letter(i));
            }
        }

        if (type == TYPE_SINGLE && correctLabels.size() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "单选题必须且只能有一个正确选项");
        }
        if (type == TYPE_MULTI && correctLabels.size() < 2) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "多选题至少需要两个正确选项");
        }
        return String.join(",", correctLabels);
    }

    /**
     * 保存选项：选项标识与排序按提交顺序重新生成
     */
    private void saveOptions(String questionId, List<QuestionOptionSaveDTO> options) {
        if (options == null || options.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<QuestionOption> beans = new ArrayList<>(options.size());
        for (int i = 0; i < options.size(); i++) {
            QuestionOptionSaveDTO item = options.get(i);
            QuestionOption bean = new QuestionOption();
            bean.setOptionId(newId());
            bean.setQuestionId(questionId);
            bean.setOptionLabel(letter(i));
            bean.setOptionContent(item.getOptionContent());
            bean.setIsCorrect(item.getIsCorrect() == null ? 0 : item.getIsCorrect());
            bean.setSortOrder(i + 1);
            bean.setCreateTime(now);
            beans.add(bean);
        }
        questionOptionService.addBatch(beans);
    }

    /**
     * 查询题目选项（按排序、创建时间升序）
     */
    private List<QuestionOptionVO> loadOptions(String questionId) {
        QuestionOptionQuery query = new QuestionOptionQuery();
        query.setQuestionId(questionId);
        query.setOrderBy("sort_order asc, create_time asc");
        return questionOptionService.findListByParam(query).stream()
                .map(po -> {
                    QuestionOptionVO vo = new QuestionOptionVO();
                    BeanUtils.copyProperties(po, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 创建人ID → 姓名 映射（当前页批量查询，避免 N+1）
     */
    private Map<Long, String> loadCreatorNameMap(List<QuestionInfo> list) {
        Set<Long> userIds = list.stream()
                .map(QuestionInfo::getCreatorId)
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

    private QuestionInfo requireQuestion(String questionId) throws BusinessException {
        if (!StringUtils.hasText(questionId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目ID不能为空");
        }
        QuestionInfo po = questionInfoService.getByQuestionId(questionId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "题目不存在");
        }
        return po;
    }

    private QuestionInfoVO convert(QuestionInfo po, String creatorName) {
        QuestionInfoVO vo = new QuestionInfoVO();
        BeanUtils.copyProperties(po, vo);
        vo.setCreatorName(creatorName);
        return vo;
    }

    private Integer nextSortOrder() {
        Integer count = questionInfoService.findCountByParam(new QuestionInfoQuery());
        return count == null ? 1 : count + 1;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String letter(int index) {
        return String.valueOf((char) ('A' + index));
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

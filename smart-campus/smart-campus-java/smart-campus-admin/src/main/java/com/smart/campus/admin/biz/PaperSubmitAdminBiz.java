package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.SubmitGradeDTO;
import com.smart.campus.admin.entity.vo.PaperSubmitAdminVO;
import com.smart.campus.admin.entity.vo.PaperSubmitDetailAdminVO;
import com.smart.campus.admin.entity.vo.SubmitAnswerAdminVO;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.query.PaperSubmitAnswerQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.ExamInfoService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperQuestionService;
import com.smart.campus.service.PaperSubmitAnswerService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.QuestionInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 考试提交 / 批阅业务编排（管理端）
 * 负责提交列表、答卷详情，以及简答题人工批阅后成绩汇总回写。
 * 列表关联数据按当前页 IN 批量查询，避免 N+1。
 */
@Service
public class PaperSubmitAdminBiz {

    /**
     * 提交状态：已提交待批阅 / 批阅完成
     */
    private static final int SUBMIT_STATUS_PENDING = 1;
    private static final int SUBMIT_STATUS_FINISHED = 2;

    /**
     * 题型：简答
     */
    private static final int QUESTION_TYPE_SHORT = 4;

    /**
     * 判分方式：人工批阅
     */
    private static final int GRADE_TYPE_MANUAL = 2;

    /**
     * 提交类型：课后习题
     */
    private static final int SUBMIT_TYPE_HOMEWORK = 2;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private PaperSubmitAnswerService paperSubmitAnswerService;

    @Resource
    private PaperSubmitResultService paperSubmitResultService;

    @Resource
    private QuestionInfoService questionInfoService;

    @Resource
    private StudentService studentService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private PaperQuestionService paperQuestionService;

    @Resource
    private ExamInfoService examInfoService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 分页查询考试提交列表
     */
    public PaginationResultVo<PaperSubmitAdminVO> loadDataList(PaperSubmitQuery query) {
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("submit_time desc, create_time desc");
        }
        PaginationResultVo<PaperSubmit> page = paperSubmitService.findListByPage(query);
        List<PaperSubmit> list = page.getList();
        if (list.isEmpty()) {
            return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                    page.getPageTotal(), new ArrayList<>());
        }

        List<Long> studentIds = list.stream()
                .map(PaperSubmit::getStudentId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Student> studentMap = loadStudentMap(studentIds);
        Map<Long, String> userNameMap = loadUserNameMap(studentIds);
        Map<Long, String> classNameMap = loadClassNameMap(studentMap.values().stream()
                .map(Student::getClassId).filter(Objects::nonNull).distinct().collect(Collectors.toList()));
        List<String> paperIds = list.stream()
                .map(PaperSubmit::getPaperId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        Map<String, String> paperNameMap = paperInfoService.findListByPaperIds(paperIds).stream()
                .collect(Collectors.toMap(PaperInfo::getPaperId, PaperInfo::getPaperName, (a, b) -> a));
        List<String> submitIds = list.stream().map(PaperSubmit::getSubmitId).collect(Collectors.toList());
        Map<String, PaperSubmitResult> resultMap = paperSubmitResultService.findListBySubmitIds(submitIds).stream()
                .collect(Collectors.toMap(PaperSubmitResult::getSubmitId, item -> item, (a, b) -> a));

        List<PaperSubmitAdminVO> voList = new ArrayList<>();
        for (PaperSubmit po : list) {
            PaperSubmitAdminVO vo = new PaperSubmitAdminVO();
            vo.setSubmitId(po.getSubmitId());
            vo.setExamId(po.getExamId());
            vo.setPaperId(po.getPaperId());
            vo.setPaperName(paperNameMap.get(po.getPaperId()));
            vo.setStudentId(po.getStudentId());
            vo.setStatus(po.getStatus());
            vo.setSubmitTime(po.getSubmitTime());

            Student student = po.getStudentId() == null ? null : studentMap.get(po.getStudentId());
            if (student != null) {
                vo.setStudentNo(student.getStudentNo());
                vo.setClassName(classNameMap.get(student.getClassId()));
            }
            vo.setStudentName(userNameMap.get(po.getStudentId()));

            PaperSubmitResult result = resultMap.get(po.getSubmitId());
            if (result != null) {
                vo.setTotalScore(result.getTotalScore());
                vo.setObjectiveScore(result.getObjectiveScore());
                vo.setSubjectiveScore(result.getSubjectiveScore());
                vo.setScore(result.getScore());
                vo.setPassScore(result.getPassScore());
                vo.setIsPass(result.getIsPass());
                vo.setSubjectiveTotal(result.getSubjectiveTotal());
                vo.setSubjectivePending(result.getSubjectivePending());
            }
            voList.add(vo);
        }
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(),
                page.getPageTotal(), voList);
    }

    /**
     * 答卷详情（含逐题明细，用于批阅）
     */
    public PaperSubmitDetailAdminVO detail(String submitId) throws BusinessException {
        PaperSubmit submit = requireSubmit(submitId);
        PaperSubmitResult result = paperSubmitResultService.getBySubmitId(submit.getSubmitId());

        // 试卷编排顺序 + 大题分组：按 paper_question 的 sort_order / group_name 还原
        Map<String, Integer> orderMap = new HashMap<>();
        Map<String, String> groupMap = new HashMap<>();
        if (StringUtils.hasText(submit.getPaperId())) {
            PaperQuestionQuery paperQuestionQuery = new PaperQuestionQuery();
            paperQuestionQuery.setPaperId(submit.getPaperId());
            paperQuestionQuery.setOrderBy("sort_order asc, question_no asc");
            int orderIndex = 0;
            for (PaperQuestion paperQuestion : paperQuestionService.findListByParam(paperQuestionQuery)) {
                orderMap.put(paperQuestion.getPaperQuestionId(), orderIndex++);
                groupMap.put(paperQuestion.getPaperQuestionId(), paperQuestion.getGroupName());
            }
        }
        PaperSubmitAnswerQuery answerQuery = new PaperSubmitAnswerQuery();
        answerQuery.setSubmitId(submit.getSubmitId());
        List<PaperSubmitAnswer> answers = paperSubmitAnswerService.findListByParam(answerQuery).stream()
                .sorted(Comparator.comparing(item -> orderMap.getOrDefault(
                        item.getPaperQuestionId(), Integer.MAX_VALUE)))
                .collect(Collectors.toList());

        List<String> questionIds = answers.stream()
                .map(PaperSubmitAnswer::getQuestionId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        Map<String, QuestionInfo> questionMap = new HashMap<>();
        for (QuestionInfo question : questionInfoService.findListByQuestionIds(questionIds)) {
            questionMap.put(question.getQuestionId(), question);
        }

        List<SubmitAnswerAdminVO> answerVOList = new ArrayList<>();
        for (PaperSubmitAnswer answer : answers) {
            SubmitAnswerAdminVO vo = new SubmitAnswerAdminVO();
            vo.setAnswerId(answer.getAnswerId());
            vo.setQuestionId(answer.getQuestionId());
            vo.setQuestionType(answer.getQuestionType());
            vo.setGroupName(groupMap.get(answer.getPaperQuestionId()));
            vo.setQuestionNo(answer.getQuestionNo());
            QuestionInfo question = questionMap.get(answer.getQuestionId());
            vo.setQuestionContent(question == null ? null : question.getQuestionContent());
            vo.setQuestionScore(answer.getQuestionScore());
            vo.setStudentAnswer(answer.getStudentAnswer());
            vo.setCorrectAnswer(answer.getCorrectAnswer());
            vo.setIsCorrect(answer.getIsCorrect());
            vo.setScoreObtained(answer.getScoreObtained());
            vo.setGradeType(answer.getGradeType());
            vo.setTeacherComment(answer.getTeacherComment());
            answerVOList.add(vo);
        }

        PaperSubmitDetailAdminVO vo = new PaperSubmitDetailAdminVO();
        vo.setSubmitId(submit.getSubmitId());
        vo.setExamId(submit.getExamId());
        vo.setPaperId(submit.getPaperId());
        vo.setStudentId(submit.getStudentId());
        vo.setStatus(submit.getStatus());
        vo.setSubmitTime(submit.getSubmitTime());
        vo.setAnswers(answerVOList);

        if (StringUtils.hasText(submit.getExamId())) {
            ExamInfo exam = examInfoService.getByExamId(submit.getExamId());
            vo.setExamName(exam == null ? null : exam.getExamName());
        }
        if (StringUtils.hasText(submit.getPaperId())) {
            PaperInfo paper = paperInfoService.getByPaperId(submit.getPaperId());
            vo.setPaperName(paper == null ? null : paper.getPaperName());
        }
        Student student = submit.getStudentId() == null ? null : studentService.getByUserId(submit.getStudentId());
        if (student != null) {
            vo.setStudentNo(student.getStudentNo());
            if (student.getClassId() != null) {
                vo.setClassName(loadClassNameMap(List.of(student.getClassId())).get(student.getClassId()));
            }
        }
        if (submit.getStudentId() != null) {
            vo.setStudentName(loadUserNameMap(List.of(submit.getStudentId())).get(submit.getStudentId()));
        }

        if (result != null) {
            vo.setTotalScore(result.getTotalScore());
            vo.setObjectiveScore(result.getObjectiveScore());
            vo.setSubjectiveScore(result.getSubjectiveScore());
            vo.setScore(result.getScore());
            vo.setPassScore(result.getPassScore());
            vo.setIsPass(result.getIsPass());
            vo.setCorrectCount(result.getCorrectCount());
            vo.setWrongCount(result.getWrongCount());
            vo.setSubjectiveTotal(result.getSubjectiveTotal());
            vo.setSubjectivePending(result.getSubjectivePending());
        }
        return vo;
    }

    /**
     * 简答题人工批阅并回写成绩汇总
     */
    @Transactional(rollbackFor = Exception.class)
    public void gradeAnswer(SubmitGradeDTO dto) throws BusinessException {
        if (dto == null || !StringUtils.hasText(dto.getAnswerId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细ID不能为空");
        }
        PaperSubmitAnswer answer = paperSubmitAnswerService.getByAnswerId(dto.getAnswerId());
        if (answer == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细不存在");
        }
        if (answer.getQuestionType() == null || answer.getQuestionType() != QUESTION_TYPE_SHORT
                || answer.getGradeType() == null || answer.getGradeType() != GRADE_TYPE_MANUAL) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅简答题支持人工批阅");
        }
        BigDecimal maxScore = answer.getQuestionScore() == null ? BigDecimal.ZERO : answer.getQuestionScore();
        BigDecimal score = dto.getScoreObtained();
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(maxScore) > 0) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(),
                    "本题得分需在 0 到 " + maxScore.stripTrailingZeros().toPlainString() + " 之间");
        }

        Date now = new Date();
        Long graderId = AdminLoginContext.getUserId();
        PaperSubmitAnswer updateAnswer = new PaperSubmitAnswer();
        updateAnswer.setScoreObtained(score);
        // 满分记为正确，否则记为错误；批阅后 is_correct 不再为空，前端据此结束“待批阅”状态
        updateAnswer.setIsCorrect(score.compareTo(maxScore) >= 0 ? 1 : 0);
        updateAnswer.setTeacherComment(trim(dto.getTeacherComment()));
        updateAnswer.setGraderId(graderId);
        updateAnswer.setGradeTime(now);
        updateAnswer.setUpdateTime(now);
        paperSubmitAnswerService.updateByAnswerId(updateAnswer, answer.getAnswerId());

        rollupResult(answer.getSubmitId(), now, graderId);
    }

    /**
     * 批量批阅：一次性保存同一份答卷下多道简答题的得分与评语，再统一汇总成绩
     */
    @Transactional(rollbackFor = Exception.class)
    public int gradeBatch(String submitId, List<SubmitGradeDTO> gradeList) throws BusinessException {
        requireSubmit(submitId);
        if (gradeList == null || gradeList.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请先填写要批阅的简答题得分");
        }

        // 一次查出该答卷全部答题明细，避免逐题查询
        PaperSubmitAnswerQuery answerQuery = new PaperSubmitAnswerQuery();
        answerQuery.setSubmitId(submitId);
        Map<String, PaperSubmitAnswer> answerMap = new HashMap<>();
        for (PaperSubmitAnswer answer : paperSubmitAnswerService.findListByParam(answerQuery)) {
            answerMap.put(answer.getAnswerId(), answer);
        }

        Date now = new Date();
        Long graderId = AdminLoginContext.getUserId();
        List<PaperSubmitAnswer> updates = new ArrayList<>();
        Set<String> handledIds = new HashSet<>();
        for (SubmitGradeDTO dto : gradeList) {
            if (dto == null || !StringUtils.hasText(dto.getAnswerId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细ID不能为空");
            }
            if (!handledIds.add(dto.getAnswerId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细重复提交");
            }
            PaperSubmitAnswer answer = answerMap.get(dto.getAnswerId());
            if (answer == null) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答题明细不存在");
            }
            if (answer.getQuestionType() == null || answer.getQuestionType() != QUESTION_TYPE_SHORT
                    || answer.getGradeType() == null || answer.getGradeType() != GRADE_TYPE_MANUAL) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅简答题支持人工批阅");
            }
            BigDecimal maxScore = answer.getQuestionScore() == null ? BigDecimal.ZERO : answer.getQuestionScore();
            BigDecimal score = dto.getScoreObtained();
            if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(maxScore) > 0) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(),
                        "第 " + answer.getQuestionNo() + " 题得分需在 0 到 "
                                + maxScore.stripTrailingZeros().toPlainString() + " 之间");
            }
            PaperSubmitAnswer updateAnswer = new PaperSubmitAnswer();
            updateAnswer.setAnswerId(answer.getAnswerId());
            updateAnswer.setScoreObtained(score);
            // 满分记为正确，否则记为错误；批阅后 is_correct 不再为空，前端据此结束“待批阅”状态
            updateAnswer.setIsCorrect(score.compareTo(maxScore) >= 0 ? 1 : 0);
            updateAnswer.setTeacherComment(trim(dto.getTeacherComment()));
            updates.add(updateAnswer);
        }

        paperSubmitAnswerService.updateGradeBatch(updates, graderId, now);
        rollupResult(submitId, now, graderId);
        return updates.size();
    }

    /**
     * 重新汇总提交成绩：客观题 + 主观题得分、未批阅数、及格判定、提交状态
     */
    private void rollupResult(String submitId, Date now, Long graderId) {
        PaperSubmit submit = paperSubmitService.getBySubmitId(submitId);
        int previousStatus = submit == null || submit.getStatus() == null ? -1 : submit.getStatus();

        PaperSubmitAnswerQuery answerQuery = new PaperSubmitAnswerQuery();
        answerQuery.setSubmitId(submitId);
        List<PaperSubmitAnswer> answers = paperSubmitAnswerService.findListByParam(answerQuery);

        BigDecimal objectiveScore = BigDecimal.ZERO;
        BigDecimal subjectiveScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;
        int subjectiveTotal = 0;
        int subjectivePending = 0;
        for (PaperSubmitAnswer answer : answers) {
            boolean shortQuestion = answer.getQuestionType() != null && answer.getQuestionType() == QUESTION_TYPE_SHORT;
            BigDecimal obtained = answer.getScoreObtained();
            if (shortQuestion) {
                subjectiveTotal++;
                // 得分列 NOT NULL 默认 0，未批阅简答题以 grade_time 是否为空判定待批阅
                if (answer.getGradeTime() == null) {
                    subjectivePending++;
                } else if (obtained != null) {
                    subjectiveScore = subjectiveScore.add(obtained);
                }
                continue;
            }
            if (obtained != null) {
                objectiveScore = objectiveScore.add(obtained);
            }
            if (answer.getIsCorrect() != null && answer.getIsCorrect() == 1) {
                correctCount++;
            } else {
                wrongCount++;
            }
        }

        int submitStatus = subjectivePending > 0 ? SUBMIT_STATUS_PENDING : SUBMIT_STATUS_FINISHED;
        BigDecimal score = objectiveScore.add(subjectiveScore);

        PaperSubmitResult result = paperSubmitResultService.getBySubmitId(submitId);
        BigDecimal passScore = result == null ? BigDecimal.ZERO
                : (result.getPassScore() == null ? BigDecimal.ZERO : result.getPassScore());
        Integer isPass = computeIsPass(score, passScore);

        PaperSubmit updateSubmit = new PaperSubmit();
        updateSubmit.setStatus(submitStatus);
        updateSubmit.setUpdateTime(now);
        paperSubmitService.updateBySubmitId(updateSubmit, submitId);

        PaperSubmitResult updateResult = new PaperSubmitResult();
        updateResult.setObjectiveScore(objectiveScore);
        updateResult.setSubjectiveScore(subjectiveScore);
        updateResult.setScore(score);
        updateResult.setCorrectCount(correctCount);
        updateResult.setWrongCount(wrongCount);
        updateResult.setSubjectiveTotal(subjectiveTotal);
        updateResult.setSubjectivePending(subjectivePending);
        updateResult.setUpdateTime(now);
        if (submitStatus == SUBMIT_STATUS_FINISHED) {
            updateResult.setIsPass(isPass);
            updateResult.setGradedBy(graderId);
            updateResult.setGradedTime(now);
        }
        paperSubmitResultService.updateBySubmitId(updateResult, submitId);

        // 批阅完成状态流转（未完成 → 完成）时，向学生下发批阅消息
        if (submitStatus == SUBMIT_STATUS_FINISHED && previousStatus != SUBMIT_STATUS_FINISHED) {
            sendGradeMessage(submit, score, passScore, isPass, graderId);
        }
    }

    /**
     * 向学生下发批阅完成消息：课后习题 → 课后习题批阅；考试 → 考试批阅
     */
    private void sendGradeMessage(PaperSubmit submit, BigDecimal score, BigDecimal passScore, Integer isPass,
            Long graderId) {
        if (submit == null || submit.getStudentId() == null) {
            return;
        }
        boolean isHomework = submit.getSubmitType() != null && submit.getSubmitType() == SUBMIT_TYPE_HOMEWORK;
        String targetName = null;
        if (isHomework) {
            if (StringUtils.hasText(submit.getPaperId())) {
                PaperInfo paper = paperInfoService.getByPaperId(submit.getPaperId());
                if (paper != null && StringUtils.hasText(paper.getPaperName())) {
                    targetName = paper.getPaperName();
                }
            }
        } else if (StringUtils.hasText(submit.getExamId())) {
            ExamInfo exam = examInfoService.getByExamId(submit.getExamId());
            if (exam != null && StringUtils.hasText(exam.getExamName())) {
                targetName = exam.getExamName();
            }
        }
        if (!StringUtils.hasText(targetName) && StringUtils.hasText(submit.getPaperId())) {
            PaperInfo paper = paperInfoService.getByPaperId(submit.getPaperId());
            if (paper != null && StringUtils.hasText(paper.getPaperName())) {
                targetName = paper.getPaperName();
            }
        }
        if (!StringUtils.hasText(targetName)) {
            targetName = isHomework ? "课后习题" : "考试";
        }

        String title = isHomework ? "课后习题批阅完成：" + targetName : "考试成绩已发布：" + targetName;
        String passText = isPass != null && isPass == 1 ? "已通过" : "未通过";
        String content = (isHomework ? "你的课后习题《" : "你的考试《") + targetName + "》已批阅完成，最终得分 "
                + formatScore(score) + " 分（及格线 " + formatScore(passScore) + " 分），" + passText + "，点击查看批阅详情。";
        messageSendService.sendMessage(
                isHomework ? MessageTypeEnum.HOMEWORK_GRADE.getType() : MessageTypeEnum.EXAM_GRADE.getType(),
                title, content, submit.getSubmitId(), submit.getCourseId(), graderId,
                List.of(submit.getStudentId()));
    }

    private String formatScore(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private Integer computeIsPass(BigDecimal score, BigDecimal passScore) {
        if (passScore == null || passScore.compareTo(BigDecimal.ZERO) <= 0) {
            return 1;
        }
        return score.compareTo(passScore) >= 0 ? 1 : 0;
    }

    private PaperSubmit requireSubmit(String submitId) throws BusinessException {
        if (!StringUtils.hasText(submitId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "提交ID不能为空");
        }
        PaperSubmit submit = paperSubmitService.getBySubmitId(submitId);
        if (submit == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "答卷不存在");
        }
        return submit;
    }

    private Map<Long, Student> loadStudentMap(List<Long> studentIds) {
        Map<Long, Student> map = new HashMap<>();
        if (studentIds == null || studentIds.isEmpty()) {
            return map;
        }
        StudentQuery query = new StudentQuery();
        query.setUserIds(studentIds);
        for (Student student : studentService.findListByParam(query)) {
            map.put(student.getUserId(), student);
        }
        return map;
    }

    private Map<Long, String> loadUserNameMap(List<Long> userIds) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = userIds == null ? Set.of() : userIds.stream()
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(distinctIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    private Map<Long, String> loadClassNameMap(List<Long> classIds) {
        Map<Long, String> map = new HashMap<>();
        List<Long> distinctIds = classIds == null ? new ArrayList<>() : classIds.stream()
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (ClassInfo classInfo : classInfoService.findListByClassIds(distinctIds)) {
            map.put(classInfo.getClassId(), classInfo.getClassName());
        }
        return map;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}

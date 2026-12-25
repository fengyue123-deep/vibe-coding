package com.smart.campus.web.biz;

import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.ExamClass;
import com.smart.campus.entity.po.ExamInfo;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ExamClassQuery;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.query.PaperSubmitAnswerQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.ExamClassService;
import com.smart.campus.service.ExamInfoService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperQuestionService;
import com.smart.campus.service.PaperSubmitAnswerService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.QuestionInfoService;
import com.smart.campus.service.QuestionOptionService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.ExamAnswerItemDTO;
import com.smart.campus.web.entity.dto.ExamSubmitDTO;
import com.smart.campus.web.entity.vo.ExamAnswerDetailWebVO;
import com.smart.campus.web.entity.vo.ExamInfoWebVO;
import com.smart.campus.web.entity.vo.ExamQuestionOptionWebVO;
import com.smart.campus.web.entity.vo.ExamQuestionWebVO;
import com.smart.campus.web.entity.vo.ExamResultWebVO;
import com.smart.campus.web.entity.vo.ExamTakeWebVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 学生端在线考试业务编排
 * 考试范围：当前登录学生班级 → exam_class 关联 → exam_info。
 * 列表状态（待参加 / 进行中 / 已结束）按开考时间与截止时间实时计算；
 * 作答：题目不含答案，提交后客观题自动判分、简答题标记待人工批阅并落库成绩汇总。
 */
@Service
public class ExamInfoWebBiz {

    /**
     * 考试状态：启用
     */
    private static final int EXAM_STATUS_ENABLED = 1;

    /**
     * 试卷类型：考试试卷
     */
    private static final int PAPER_TYPE_EXAM = 2;

    /**
     * 提交类型：考试
     */
    private static final int SUBMIT_TYPE_EXAM = 1;

    /**
     * 提交状态：已提交待批阅
     */
    private static final int SUBMIT_STATUS_PENDING = 1;

    /**
     * 提交状态：批阅完成
     */
    private static final int SUBMIT_STATUS_FINISHED = 2;

    /**
     * 题型：单选 / 多选 / 判断 / 简答
     */
    private static final int QUESTION_TYPE_SINGLE = 1;
    private static final int QUESTION_TYPE_MULTI = 2;
    private static final int QUESTION_TYPE_JUDGE = 3;
    private static final int QUESTION_TYPE_SHORT = 4;

    /**
     * 判分方式：系统自动 / 人工批阅
     */
    private static final int GRADE_TYPE_AUTO = 1;
    private static final int GRADE_TYPE_MANUAL = 2;

    /**
     * 考试状态：待参加
     */
    private static final String STATUS_PENDING = "pending";

    /**
     * 考试状态：进行中
     */
    private static final String STATUS_ONGOING = "ongoing";

    /**
     * 考试状态：已结束
     */
    private static final String STATUS_FINISHED = "finished";

    @Resource
    private StudentService studentService;

    @Resource
    private ExamClassService examClassService;

    @Resource
    private ExamInfoService examInfoService;

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private PaperQuestionService paperQuestionService;

    @Resource
    private QuestionInfoService questionInfoService;

    @Resource
    private QuestionOptionService questionOptionService;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private PaperSubmitAnswerService paperSubmitAnswerService;

    @Resource
    private PaperSubmitResultService paperSubmitResultService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 学生在线考试列表：当前班级关联的启用考试
     */
    public List<ExamInfoWebVO> loadExamList() {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            return new ArrayList<>();
        }

        List<String> examIds = loadClassExamIds(student.getClassId());
        if (examIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<ExamInfo> exams = examInfoService.findListByExamIds(examIds).stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == EXAM_STATUS_ENABLED)
                .sorted(Comparator.comparing(ExamInfo::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        if (exams.isEmpty()) {
            return new ArrayList<>();
        }

        // 试卷信息（题目数 / 满分）与课程名称：一次 IN 查询
        List<String> paperIds = exams.stream()
                .map(ExamInfo::getPaperId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        List<String> courseIds = exams.stream()
                .map(ExamInfo::getCourseId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());

        Map<String, PaperInfo> paperMap = new HashMap<>();
        for (PaperInfo paper : paperInfoService.findListByPaperIds(paperIds)) {
            paperMap.put(paper.getPaperId(), paper);
        }
        Map<String, CourseInfo> courseMap = new HashMap<>();
        for (CourseInfo course : courseInfoService.findListByCourseIds(courseIds)) {
            courseMap.put(course.getCourseId(), course);
        }

        // 当前学生在本批次考试中的提交状态（待批阅 / 批阅完成）：一次批量查询
        Map<String, PaperSubmit> submitMap = new HashMap<>();
        for (PaperSubmit submit : paperSubmitService.findListByStudentIdAndExamIds(student.getUserId(), examIds)) {
            if (StringUtils.hasText(submit.getExamId())) {
                submitMap.put(submit.getExamId(), submit);
            }
        }

        // 教师 / 创建人姓名：合并用户ID去重后一次查询
        List<Long> userIds = new ArrayList<>();
        courseMap.values().forEach(course -> {
            if (course.getTeacherId() != null) {
                userIds.add(course.getTeacherId());
            }
        });
        exams.forEach(exam -> {
            if (exam.getCreatorId() != null) {
                userIds.add(exam.getCreatorId());
            }
        });
        Map<Long, String> userNameMap = loadUserNameMap(userIds);

        Date now = new Date();
        List<ExamInfoWebVO> voList = new ArrayList<>(exams.size());
        for (ExamInfo exam : exams) {
            ExamInfoWebVO vo = new ExamInfoWebVO();
            vo.setExamId(exam.getExamId());
            vo.setExamName(exam.getExamName());
            vo.setCourseId(exam.getCourseId());
            vo.setPaperId(exam.getPaperId());
            vo.setStartTime(exam.getStartTime());
            vo.setEndTime(exam.getEndTime());
            vo.setDuration(exam.getDuration());
            vo.setPassScore(exam.getPassScore());
            vo.setDescription(exam.getDescription());

            CourseInfo course = exam.getCourseId() == null ? null : courseMap.get(exam.getCourseId());
            vo.setCourseName(course == null ? null : course.getCourseName());
            vo.setTeacherName(resolveTeacherName(exam, course, userNameMap));

            PaperInfo paper = exam.getPaperId() == null ? null : paperMap.get(exam.getPaperId());
            if (paper != null) {
                vo.setPaperName(paper.getPaperName());
                vo.setQuestionCount(paper.getQuestionCount());
                vo.setTotalScore(paper.getTotalScore());
            }

            vo.setStatus(resolveStatus(exam, now));

            PaperSubmit submit = submitMap.get(exam.getExamId());
            if (submit != null && submit.getStatus() != null && submit.getStatus() >= SUBMIT_STATUS_PENDING) {
                vo.setSubmitStatus(submit.getStatus());
            }
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 进入考试作答页：校验班级与状态，返回题目（不含答案）
     */
    public ExamTakeWebVO take(String examId) throws BusinessException {
        Student student = requireStudent();
        ExamInfo exam = requireExamForStudent(examId);
        Date now = new Date();
        String status = resolveStatus(exam, now);
        if (STATUS_PENDING.equals(status)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试尚未开始，请于开考时间后进入");
        }
        if (STATUS_FINISHED.equals(status)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试已结束，请前往查看成绩");
        }
        if (!StringUtils.hasText(exam.getPaperId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试未配置试卷");
        }
        PaperInfo paper = paperInfoService.getByPaperId(exam.getPaperId());
        if (paper == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试试卷不存在");
        }

        PaperSubmit submit = paperSubmitService.getByStudentIdAndExamId(student.getUserId(), exam.getExamId());

        ExamTakeWebVO vo = new ExamTakeWebVO();
        vo.setExamId(exam.getExamId());
        vo.setExamName(exam.getExamName());
        vo.setPaperName(paper.getPaperName());
        vo.setDescription(exam.getDescription());
        vo.setStartTime(exam.getStartTime());
        vo.setEndTime(exam.getEndTime());
        vo.setDuration(exam.getDuration());
        vo.setTotalScore(paper.getTotalScore());
        vo.setPassScore(exam.getPassScore());
        vo.setStatus(status);
        vo.setSubmitted(submit != null && submit.getStatus() != null && submit.getStatus() >= SUBMIT_STATUS_PENDING);
        vo.setSubmitStatus(submit == null ? null : submit.getStatus());
        vo.setQuestions(buildQuestionList(paper.getPaperId()));
        return vo;
    }

    /**
     * 提交考试作答：客观题自动判分、简答题待人工批阅，落库提交 / 答题明细 / 成绩汇总
     */
    @Transactional(rollbackFor = Exception.class)
    public void submit(ExamSubmitDTO dto) throws BusinessException {
        if (dto == null || !StringUtils.hasText(dto.getExamId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试ID不能为空");
        }
        Student student = requireStudent();
        ExamInfo exam = requireExamForStudent(dto.getExamId());
        Date now = new Date();
        if (exam.getStartTime() != null && now.before(exam.getStartTime())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试尚未开始，暂不能提交");
        }
        if (exam.getEndTime() != null && now.after(exam.getEndTime())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试已结束，无法提交");
        }
        if (!StringUtils.hasText(exam.getPaperId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试未配置试卷");
        }
        PaperInfo paper = paperInfoService.getByPaperId(exam.getPaperId());
        if (paper == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试试卷不存在");
        }

        PaperSubmit exist = paperSubmitService.getByStudentIdAndExamId(student.getUserId(), exam.getExamId());
        if (exist != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "本场考试已提交，请勿重复提交");
        }

        PaperQuestionQuery paperQuestionQuery = new PaperQuestionQuery();
        paperQuestionQuery.setPaperId(paper.getPaperId());
        // 按试卷编排顺序：全卷 sort_order 递增，组内 question_no
        paperQuestionQuery.setOrderBy("sort_order asc, question_no asc");
        List<PaperQuestion> paperQuestions = paperQuestionService.findListByParam(paperQuestionQuery);
        if (paperQuestions.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试试卷暂无题目");
        }

        List<String> questionIds = paperQuestions.stream()
                .map(PaperQuestion::getQuestionId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        Map<String, QuestionInfo> questionMap = new HashMap<>();
        for (QuestionInfo question : questionInfoService.findListByQuestionIds(questionIds)) {
            questionMap.put(question.getQuestionId(), question);
        }

        Map<String, String> answerInputMap = new HashMap<>();
        if (dto.getAnswers() != null) {
            for (ExamAnswerItemDTO item : dto.getAnswers()) {
                if (item != null && StringUtils.hasText(item.getQuestionId())) {
                    answerInputMap.put(item.getQuestionId(), item.getStudentAnswer());
                }
            }
        }

        String submitId = newId();
        BigDecimal objectiveScore = BigDecimal.ZERO;
        BigDecimal subjectiveScore = BigDecimal.ZERO;
        BigDecimal totalPaperScore = BigDecimal.ZERO;
        int correctCount = 0;
        int wrongCount = 0;
        int subjectiveTotal = 0;
        int subjectivePending = 0;

        List<PaperSubmitAnswer> answerList = new ArrayList<>();
        for (PaperQuestion paperQuestion : paperQuestions) {
            QuestionInfo question = questionMap.get(paperQuestion.getQuestionId());
            if (question == null) {
                continue;
            }
            Integer questionType = question.getQuestionType();
            BigDecimal questionScore = paperQuestion.getScore() != null
                    ? paperQuestion.getScore()
                    : (question.getDefaultScore() == null ? BigDecimal.ZERO : question.getDefaultScore());
            totalPaperScore = totalPaperScore.add(questionScore);

            String studentAnswer = answerInputMap.get(question.getQuestionId());
            PaperSubmitAnswer answer = new PaperSubmitAnswer();
            answer.setAnswerId(newId());
            answer.setSubmitId(submitId);
            answer.setPaperQuestionId(paperQuestion.getPaperQuestionId());
            answer.setQuestionId(question.getQuestionId());
            answer.setQuestionType(questionType);
            answer.setQuestionNo(paperQuestion.getQuestionNo() == null ? 0 : paperQuestion.getQuestionNo());
            answer.setQuestionScore(questionScore);
            answer.setStudentAnswer(studentAnswer);
            answer.setCorrectAnswer(question.getAnswer());
            answer.setCreateTime(now);
            answer.setUpdateTime(now);

            if (isObjective(questionType)) {
                boolean correct = isAnswerCorrect(questionType, studentAnswer, question.getAnswer());
                answer.setIsCorrect(correct ? 1 : 0);
                answer.setScoreObtained(correct ? questionScore : BigDecimal.ZERO);
                answer.setGradeType(GRADE_TYPE_AUTO);
                if (correct) {
                    correctCount++;
                    objectiveScore = objectiveScore.add(questionScore);
                } else {
                    wrongCount++;
                }
            } else {
                // 简答题：不自动判分，等待人工批阅
                // 得分列在库中为 NOT NULL，未批阅前置 0；是否待批阅以 grade_time 为准
                answer.setGradeType(GRADE_TYPE_MANUAL);
                answer.setScoreObtained(BigDecimal.ZERO);
                subjectiveTotal++;
                subjectivePending++;
            }
            answerList.add(answer);
        }

        int submitStatus = subjectivePending > 0 ? SUBMIT_STATUS_PENDING : SUBMIT_STATUS_FINISHED;
        BigDecimal score = objectiveScore.add(subjectiveScore);
        BigDecimal passScore = exam.getPassScore() == null ? BigDecimal.ZERO : exam.getPassScore();

        PaperSubmit submit = new PaperSubmit();
        submit.setSubmitId(submitId);
        submit.setSubmitType(SUBMIT_TYPE_EXAM);
        submit.setStudentId(student.getUserId());
        submit.setClassId(student.getClassId());
        submit.setPaperId(paper.getPaperId());
        submit.setPaperType(paper.getPaperType() == null ? PAPER_TYPE_EXAM : paper.getPaperType());
        submit.setExamId(exam.getExamId());
        submit.setCourseId(exam.getCourseId());
        submit.setStatus(submitStatus);
        submit.setSubmitTime(now);
        submit.setDurationSeconds(dto.getDurationSeconds());
        submit.setCreateTime(now);
        submit.setUpdateTime(now);
        paperSubmitService.add(submit);
        paperSubmitAnswerService.addBatch(answerList);

        PaperSubmitResult result = new PaperSubmitResult();
        result.setResultId(newId());
        result.setSubmitId(submitId);
        result.setStudentId(student.getUserId());
        result.setPaperId(paper.getPaperId());
        result.setTotalScore(totalPaperScore);
        result.setObjectiveScore(objectiveScore);
        result.setSubjectiveScore(subjectiveScore);
        result.setScore(score);
        result.setPassScore(passScore);
        Integer isPass = computeIsPass(score, passScore, submitStatus);
        result.setIsPass(isPass);
        result.setCorrectCount(correctCount);
        result.setWrongCount(wrongCount);
        result.setSubjectiveTotal(subjectiveTotal);
        result.setSubjectivePending(subjectivePending);
        result.setGradedTime(submitStatus == SUBMIT_STATUS_FINISHED ? now : null);
        result.setCreateTime(now);
        result.setUpdateTime(now);
        paperSubmitResultService.add(result);

        // 无主观题（全客观题）时提交即批阅完成，立刻向学生下发考试批阅消息；含主观题则等人工批阅后由管理端下发
        if (submitStatus == SUBMIT_STATUS_FINISHED) {
            sendExamGradeMessage(exam, paper, student, submitId, score, passScore, isPass);
        }
    }

    /**
     * 向学生下发考试批阅消息
     */
    private void sendExamGradeMessage(ExamInfo exam, PaperInfo paper, Student student, String submitId,
            BigDecimal score, BigDecimal passScore, Integer isPass) {
        if (exam == null || student == null || student.getUserId() == null) {
            return;
        }
        String examName = StringUtils.hasText(exam.getExamName()) ? exam.getExamName()
                : (paper == null ? "考试" : paper.getPaperName());
        String title = "考试成绩已发布：" + examName;
        String content = "你的考试《" + examName + "》已批阅完成，最终得分 " + formatScore(score)
                + " 分（及格线 " + formatScore(passScore) + " 分），"
                + (isPass != null && isPass == 1 ? "已通过" : "未通过") + "，点击查看成绩详情。";
        messageSendService.sendMessage(MessageTypeEnum.EXAM_GRADE.getType(), title, content, submitId,
                exam.getCourseId(), exam.getCreatorId(), List.of(student.getUserId()));
    }

    private String formatScore(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    /**
     * 查看考试成绩与答卷明细
     */
    public ExamResultWebVO result(String examId) throws BusinessException {
        Student student = requireStudent();
        if (!StringUtils.hasText(examId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试ID不能为空");
        }
        ExamInfo exam = requireExamForStudent(examId);

        PaperSubmit submit = paperSubmitService.getByStudentIdAndExamId(student.getUserId(), exam.getExamId());
        if (submit == null || submit.getStatus() == null || submit.getStatus() < SUBMIT_STATUS_PENDING) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "尚未提交本场考试");
        }
        PaperSubmitResult result = paperSubmitResultService.getBySubmitId(submit.getSubmitId());

        // 试卷编排顺序 + 大题分组：按 paper_question 的 sort_order / group_name 还原
        List<PaperQuestion> paperQuestions = loadPaperQuestions(submit.getPaperId());
        Map<String, Integer> orderMap = new HashMap<>();
        Map<String, String> groupMap = new HashMap<>();
        int orderIndex = 0;
        for (PaperQuestion paperQuestion : paperQuestions) {
            orderMap.put(paperQuestion.getPaperQuestionId(), orderIndex++);
            groupMap.put(paperQuestion.getPaperQuestionId(), paperQuestion.getGroupName());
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
        Map<String, List<QuestionOption>> optionMap = loadOptionMap(questionIds);

        List<ExamAnswerDetailWebVO> answerVOList = new ArrayList<>();
        for (PaperSubmitAnswer answer : answers) {
            QuestionInfo question = questionMap.get(answer.getQuestionId());
            ExamAnswerDetailWebVO answerVO = new ExamAnswerDetailWebVO();
            answerVO.setAnswerId(answer.getAnswerId());
            answerVO.setQuestionId(answer.getQuestionId());
            answerVO.setQuestionType(answer.getQuestionType());
            answerVO.setGroupName(groupMap.get(answer.getPaperQuestionId()));
            answerVO.setQuestionNo(answer.getQuestionNo());
            answerVO.setQuestionContent(question == null ? null : question.getQuestionContent());
            answerVO.setQuestionScore(answer.getQuestionScore());
            answerVO.setStudentAnswer(answer.getStudentAnswer());
            answerVO.setIsCorrect(answer.getIsCorrect());
            answerVO.setScoreObtained(answer.getScoreObtained());
            answerVO.setGradeType(answer.getGradeType());
            answerVO.setTeacherComment(answer.getTeacherComment());
            answerVO.setOptions(toOptionVOList(optionMap.get(answer.getQuestionId())));

            // 已提交即展示参考答案与解析（含简答题），便于学生即时复盘
            answerVO.setCorrectAnswer(answer.getCorrectAnswer());
            answerVO.setAnalysis(question == null ? null : question.getAnalysis());
            answerVOList.add(answerVO);
        }

        ExamResultWebVO vo = new ExamResultWebVO();
        vo.setSubmitId(submit.getSubmitId());
        vo.setExamId(exam.getExamId());
        vo.setExamName(exam.getExamName());
        vo.setStatus(submit.getStatus());
        vo.setSubmitTime(submit.getSubmitTime());
        vo.setAnswers(answerVOList);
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
     * 按试卷编排顺序加载卷内题目（全卷 sort_order 递增，组内 question_no）
     */
    private List<PaperQuestion> loadPaperQuestions(String paperId) {
        if (!StringUtils.hasText(paperId)) {
            return new ArrayList<>();
        }
        PaperQuestionQuery query = new PaperQuestionQuery();
        query.setPaperId(paperId);
        query.setOrderBy("sort_order asc, question_no asc");
        return paperQuestionService.findListByParam(query);
    }

    /**
     * 组装作答题目列表（不含正确答案 / 解析）
     */
    private List<ExamQuestionWebVO> buildQuestionList(String paperId) {
        List<PaperQuestion> paperQuestions = loadPaperQuestions(paperId);
        List<String> questionIds = paperQuestions.stream()
                .map(PaperQuestion::getQuestionId).filter(StringUtils::hasText).distinct().collect(Collectors.toList());
        if (questionIds.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, QuestionInfo> questionMap = new HashMap<>();
        for (QuestionInfo question : questionInfoService.findListByQuestionIds(questionIds)) {
            questionMap.put(question.getQuestionId(), question);
        }
        Map<String, List<QuestionOption>> optionMap = loadOptionMap(questionIds);

        List<ExamQuestionWebVO> voList = new ArrayList<>();
        for (PaperQuestion paperQuestion : paperQuestions) {
            QuestionInfo question = questionMap.get(paperQuestion.getQuestionId());
            if (question == null) {
                continue;
            }
            ExamQuestionWebVO vo = new ExamQuestionWebVO();
            vo.setQuestionId(question.getQuestionId());
            vo.setQuestionType(question.getQuestionType());
            vo.setGroupName(paperQuestion.getGroupName());
            vo.setQuestionNo(paperQuestion.getQuestionNo());
            vo.setQuestionContent(question.getQuestionContent());
            vo.setScore(paperQuestion.getScore() != null
                    ? paperQuestion.getScore()
                    : (question.getDefaultScore() == null ? BigDecimal.ZERO : question.getDefaultScore()));
            vo.setOptions(toOptionVOList(optionMap.get(question.getQuestionId())));
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 题目选项批量查询并按题聚合（已排序）
     */
    private Map<String, List<QuestionOption>> loadOptionMap(List<String> questionIds) {
        Map<String, List<QuestionOption>> map = new HashMap<>();
        if (questionIds == null || questionIds.isEmpty()) {
            return map;
        }
        for (QuestionOption option : questionOptionService.findListByQuestionIds(questionIds)) {
            map.computeIfAbsent(option.getQuestionId(), key -> new ArrayList<>()).add(option);
        }
        map.values().forEach(list -> list.sort(Comparator.comparing(QuestionOption::getSortOrder,
                Comparator.nullsLast(Comparator.naturalOrder()))));
        return map;
    }

    private List<ExamQuestionOptionWebVO> toOptionVOList(List<QuestionOption> options) {
        if (options == null || options.isEmpty()) {
            return new ArrayList<>();
        }
        List<ExamQuestionOptionWebVO> voList = new ArrayList<>();
        for (QuestionOption option : options) {
            ExamQuestionOptionWebVO vo = new ExamQuestionOptionWebVO();
            vo.setOptionLabel(option.getOptionLabel());
            vo.setOptionContent(option.getOptionContent());
            vo.setSortOrder(option.getSortOrder());
            voList.add(vo);
        }
        return voList;
    }

    private boolean isObjective(Integer questionType) {
        return questionType != null && (questionType == QUESTION_TYPE_SINGLE
                || questionType == QUESTION_TYPE_MULTI || questionType == QUESTION_TYPE_JUDGE);
    }

    /**
     * 客观题判定：单选 / 判断按去空白不区分大小写比较；多选按选项集合比较
     */
    private boolean isAnswerCorrect(Integer questionType, String studentAnswer, String correctAnswer) {
        if (!StringUtils.hasText(studentAnswer) || !StringUtils.hasText(correctAnswer)) {
            return false;
        }
        if (questionType == QUESTION_TYPE_MULTI) {
            return normalizeMulti(studentAnswer).equals(normalizeMulti(correctAnswer));
        }
        return studentAnswer.trim().replace(" ", "").equalsIgnoreCase(correctAnswer.trim().replace(" ", ""));
    }

    private String normalizeMulti(String answer) {
        return Arrays.stream(answer.split(","))
                .map(item -> item.trim().toUpperCase())
                .filter(StringUtils::hasText)
                .sorted()
                .collect(Collectors.joining(","));
    }

    /**
     * 及格判定：未批阅完成（status != 2）为 null；不设及格分（<=0）视为通过
     */
    private Integer computeIsPass(BigDecimal score, BigDecimal passScore, int submitStatus) {
        if (submitStatus != SUBMIT_STATUS_FINISHED) {
            return null;
        }
        if (passScore == null || passScore.compareTo(BigDecimal.ZERO) <= 0) {
            return 1;
        }
        return score.compareTo(passScore) >= 0 ? 1 : 0;
    }

    private Student requireStudent() throws BusinessException {
        Student student = studentService.getByUserId(StudentLoginContext.getUserId());
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级，暂无法参加考试");
        }
        return student;
    }

    /**
     * 校验考试存在、启用且在当前学生班级范围内
     */
    private ExamInfo requireExamForStudent(String examId) throws BusinessException {
        if (!StringUtils.hasText(examId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试ID不能为空");
        }
        Student student = studentService.getByUserId(StudentLoginContext.getUserId());
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级，暂无法参加考试");
        }
        ExamInfo exam = examInfoService.getByExamId(examId);
        if (exam == null || exam.getStatus() == null || exam.getStatus() != EXAM_STATUS_ENABLED) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "考试不存在或已停用");
        }
        if (!loadClassExamIds(student.getClassId()).contains(exam.getExamId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权参加该考试");
        }
        return exam;
    }

    /**
     * 当前班级关联的考试ID集合
     */
    private List<String> loadClassExamIds(Long classId) {
        ExamClassQuery query = new ExamClassQuery();
        query.setClassId(classId);
        return examClassService.findListByParam(query).stream()
                .map(ExamClass::getExamId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 教师姓名：优先课程授课教师，跨课程统考时取创建人姓名
     */
    private String resolveTeacherName(ExamInfo exam, CourseInfo course, Map<Long, String> userNameMap) {
        if (course != null && course.getTeacherId() != null) {
            return userNameMap.get(course.getTeacherId());
        }
        if (exam.getCreatorId() != null) {
            return userNameMap.get(exam.getCreatorId());
        }
        return null;
    }

    /**
     * 按开考 / 截止时间计算考试状态
     */
    private String resolveStatus(ExamInfo exam, Date now) {
        Date start = exam.getStartTime();
        Date end = exam.getEndTime();
        if (start != null && now.before(start)) {
            return STATUS_PENDING;
        }
        if (end != null && now.after(end)) {
            return STATUS_FINISHED;
        }
        return STATUS_ONGOING;
    }

    /**
     * 用户ID → 姓名 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadUserNameMap(List<Long> ids) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = ids.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(distinctIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

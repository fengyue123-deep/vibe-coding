package com.smart.campus.web.biz;

import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperQuestion;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitAnswer;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.QuestionInfo;
import com.smart.campus.entity.po.QuestionOption;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.PaperQuestionQuery;
import com.smart.campus.entity.query.PaperSubmitAnswerQuery;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperQuestionService;
import com.smart.campus.service.PaperSubmitAnswerService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.QuestionInfoService;
import com.smart.campus.service.QuestionOptionService;
import com.smart.campus.service.StudentService;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.dto.ExamAnswerItemDTO;
import com.smart.campus.web.entity.dto.HomeworkSubmitDTO;
import com.smart.campus.web.entity.vo.ExamAnswerDetailWebVO;
import com.smart.campus.web.entity.vo.ExamQuestionOptionWebVO;
import com.smart.campus.web.entity.vo.ExamQuestionWebVO;
import com.smart.campus.web.entity.vo.HomeworkResultWebVO;
import com.smart.campus.web.entity.vo.HomeworkTakeWebVO;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 学生端课后习题业务编排
 * 课后习题以 course_resource（resource_type=3）挂载在课时下，resource_id 即 paper_info.paper_id；
 * 作答：题目不含答案，提交后客观题自动判分、简答题标记待人工批阅并落库成绩汇总。
 * 提交记录复用 paper_submit（submit_type=2，course_resource_id=course_resource.id）。
 */
@Service
public class HomeworkWebBiz {

    /**
     * 资源类型：课后习题
     */
    private static final int RESOURCE_TYPE_HOMEWORK = 3;

    /**
     * 试卷类型：课后习题
     */
    private static final int PAPER_TYPE_HOMEWORK = 1;

    /**
     * 提交类型：课后习题
     */
    private static final int SUBMIT_TYPE_HOMEWORK = 2;

    /**
     * 提交状态：已提交待批阅 / 批阅完成
     */
    private static final int SUBMIT_STATUS_PENDING = 1;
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

    @Resource
    private StudentService studentService;

    @Resource
    private CourseResourceService courseResourceService;

    @Resource
    private CourseClassService courseClassService;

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
    private MessageSendService messageSendService;

    /**
     * 进入课后习题作答页：校验资源与课程归属，返回题目（不含答案）
     * redo=true 表示重做：忽略历史提交状态，返回空白作答页
     */
    public HomeworkTakeWebVO take(String courseResourceId, boolean redo) throws BusinessException {
        Student student = requireStudent();
        CourseResource resource = requireResourceForStudent(student, courseResourceId);
        PaperInfo paper = requirePaper(resource);

        PaperSubmit submit = paperSubmitService.getByStudentIdAndCourseResourceId(
                student.getUserId(), resource.getId());
        // 老师已批阅完成（status=2）后不允许再重复练习
        if (redo && submit != null && submit.getStatus() != null
                && submit.getStatus() == SUBMIT_STATUS_FINISHED) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "老师已批阅完成，不能重复练习");
        }
        boolean submitted = !redo && submit != null
                && submit.getStatus() != null && submit.getStatus() >= SUBMIT_STATUS_PENDING;

        HomeworkTakeWebVO vo = new HomeworkTakeWebVO();
        vo.setCourseResourceId(resource.getId());
        vo.setPaperId(paper.getPaperId());
        vo.setHomeworkName(paper.getPaperName());
        vo.setDescription(paper.getDescription());
        vo.setCourseId(resource.getCourseId());
        vo.setLessonId(resource.getLessonId());
        vo.setDuration(paper.getDuration());
        vo.setTotalScore(paper.getTotalScore());
        vo.setPassScore(paper.getPassScore());
        vo.setSubmitted(submitted);
        vo.setSubmitStatus(submitted ? submit.getStatus() : null);
        vo.setQuestions(buildQuestionList(paper.getPaperId()));
        return vo;
    }

    /**
     * 提交课后习题作答：客观题自动判分、简答题待人工批阅，落库提交 / 答题明细 / 成绩汇总
     */
    @Transactional(rollbackFor = Exception.class)
    public void submit(HomeworkSubmitDTO dto) throws BusinessException {
        if (dto == null || !StringUtils.hasText(dto.getCourseResourceId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题ID不能为空");
        }
        Student student = requireStudent();
        CourseResource resource = requireResourceForStudent(student, dto.getCourseResourceId());
        PaperInfo paper = requirePaper(resource);

        PaperSubmit exist = paperSubmitService.getByStudentIdAndCourseResourceId(
                student.getUserId(), resource.getId());
        if (exist != null) {
            // 老师已批阅完成（status=2）后不允许重做覆盖成绩
            if (exist.getStatus() != null && exist.getStatus() == SUBMIT_STATUS_FINISHED) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "老师已批阅完成，不能重复练习");
            }
            if (!Boolean.TRUE.equals(dto.getRedo())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该课后习题已提交，请勿重复提交");
            }
            // 重做：覆盖历史提交（清理旧答题明细 / 成绩 / 提交记录）
            deleteSubmitCascade(exist.getSubmitId());
        }

        List<PaperQuestion> paperQuestions = loadPaperQuestions(paper.getPaperId());
        if (paperQuestions.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题暂无题目");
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

        Date now = new Date();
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
                // 简答题由教师人工批阅：先记为待批阅，得分暂记 0
                answer.setGradeType(GRADE_TYPE_MANUAL);
                answer.setScoreObtained(BigDecimal.ZERO);
                subjectiveTotal++;
                subjectivePending++;
            }
            answerList.add(answer);
        }

        int submitStatus = subjectivePending > 0 ? SUBMIT_STATUS_PENDING : SUBMIT_STATUS_FINISHED;
        BigDecimal score = objectiveScore.add(subjectiveScore);
        BigDecimal passScore = paper.getPassScore() == null ? BigDecimal.ZERO : paper.getPassScore();

        PaperSubmit submit = new PaperSubmit();
        submit.setSubmitId(submitId);
        submit.setSubmitType(SUBMIT_TYPE_HOMEWORK);
        submit.setStudentId(student.getUserId());
        submit.setClassId(student.getClassId());
        submit.setPaperId(paper.getPaperId());
        submit.setPaperType(paper.getPaperType() == null ? PAPER_TYPE_HOMEWORK : paper.getPaperType());
        submit.setCourseResourceId(resource.getId());
        submit.setCourseId(resource.getCourseId());
        submit.setLessonId(resource.getLessonId());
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

        // 无主观题（全客观题）时提交即批阅完成，立刻向学生下发课后习题批阅消息；含主观题则等人工批阅后由管理端下发
        if (submitStatus == SUBMIT_STATUS_FINISHED) {
            sendHomeworkGradeMessage(resource, paper, student, submitId, score, passScore, isPass);
        }
    }

    /**
     * 向学生下发课后习题批阅消息
     */
    private void sendHomeworkGradeMessage(CourseResource resource, PaperInfo paper, Student student,
            String submitId, BigDecimal score, BigDecimal passScore, Integer isPass) {
        if (resource == null || student == null || student.getUserId() == null) {
            return;
        }
        String homeworkName = paper != null && StringUtils.hasText(paper.getPaperName())
                ? paper.getPaperName() : "课后习题";
        Long senderId = null;
        if (StringUtils.hasText(resource.getCourseId())) {
            CourseInfo course = courseInfoService.getByCourseId(resource.getCourseId());
            if (course != null) {
                senderId = course.getTeacherId();
            }
        }
        String title = "课后习题批阅完成：" + homeworkName;
        String content = "你的课后习题《" + homeworkName + "》已批阅完成，最终得分 " + formatScore(score)
                + " 分（及格线 " + formatScore(passScore) + " 分），"
                + (isPass != null && isPass == 1 ? "已通过" : "未通过") + "，点击查看批阅详情。";
        messageSendService.sendMessage(MessageTypeEnum.HOMEWORK_GRADE.getType(), title, content, submitId,
                resource.getCourseId(), senderId, List.of(student.getUserId()));
    }

    private String formatScore(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    /**
     * 查看课后习题结果与答卷明细
     */
    public HomeworkResultWebVO result(String courseResourceId) throws BusinessException {
        Student student = requireStudent();
        CourseResource resource = requireResourceForStudent(student, courseResourceId);

        PaperSubmit submit = paperSubmitService.getByStudentIdAndCourseResourceId(
                student.getUserId(), resource.getId());
        if (submit == null || submit.getStatus() == null || submit.getStatus() < SUBMIT_STATUS_PENDING) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "尚未提交该课后习题");
        }
        PaperSubmitResult result = paperSubmitResultService.getBySubmitId(submit.getSubmitId());
        PaperInfo paper = StringUtils.hasText(submit.getPaperId())
                ? paperInfoService.getByPaperId(submit.getPaperId()) : null;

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

        HomeworkResultWebVO vo = new HomeworkResultWebVO();
        vo.setSubmitId(submit.getSubmitId());
        vo.setCourseResourceId(resource.getId());
        vo.setPaperId(submit.getPaperId());
        vo.setHomeworkName(paper == null ? null : paper.getPaperName());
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
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级，暂无法作答课后习题");
        }
        return student;
    }

    /**
     * 校验课后习题资源存在、类型正确且所属课程在当前学生班级范围内
     */
    private CourseResource requireResourceForStudent(Student student, String courseResourceId)
            throws BusinessException {
        if (!StringUtils.hasText(courseResourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题ID不能为空");
        }
        CourseResource resource = courseResourceService.getById(courseResourceId);
        if (resource == null || resource.getResourceType() == null
                || resource.getResourceType() != RESOURCE_TYPE_HOMEWORK) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题不存在");
        }
        if (!loadClassCourseIds(student.getClassId()).contains(resource.getCourseId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权作答该课后习题");
        }
        return resource;
    }

    private PaperInfo requirePaper(CourseResource resource) throws BusinessException {
        if (!StringUtils.hasText(resource.getResourceId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题未关联试卷");
        }
        PaperInfo paper = paperInfoService.getByPaperId(resource.getResourceId());
        if (paper == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课后习题试卷不存在");
        }
        return paper;
    }

    /**
     * 当前班级关联的全部课程ID（去重）
     */
    private List<String> loadClassCourseIds(Long classId) {
        CourseClassQuery query = new CourseClassQuery();
        query.setClassId(classId);
        return courseClassService.findListByParam(query).stream()
                .map(CourseClass::getCourseId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 清理历史提交关联数据（重做覆盖前调用）
     */
    private void deleteSubmitCascade(String submitId) {
        paperSubmitAnswerService.deleteBySubmitId(submitId);
        paperSubmitResultService.deleteBySubmitId(submitId);
        paperSubmitService.deleteBySubmitId(submitId);
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

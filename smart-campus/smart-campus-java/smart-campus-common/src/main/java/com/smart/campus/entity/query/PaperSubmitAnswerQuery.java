package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 学生答题明细表（含自动/人工判分）查询对象
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmitAnswerQuery extends BaseParam {
	/**
	 * 答题明细ID（UUID）
	*/

	private String answerId;

	private String answerIdFuzzy;

	/**
	 * 提交ID（paper_submit.submit_id）
	*/

	private String submitId;

	private String submitIdFuzzy;

	/**
	 * 试卷题目关联ID（paper_question.paper_question_id）
	*/

	private String paperQuestionId;

	private String paperQuestionIdFuzzy;

	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;

	private String questionIdFuzzy;

	/**
	 * 题型快照：1单选 2多选 3判断 4简答
	*/

	private Integer questionType;

	/**
	 * 题号（卷内顺序）
	*/

	private Integer questionNo;

	/**
	 * 本卷该题满分（paper_question.score 快照）
	*/

	private BigDecimal questionScore;

	/**
	 * 学生答案：选择存选项标识(A / A,C，多选升序逗号分隔)；判断存 正确/错误；简答存文本
	*/

	private String studentAnswer;

	private String studentAnswerFuzzy;

	/**
	 * 参考答案快照（question_info.answer）
	*/

	private String correctAnswer;

	private String correctAnswerFuzzy;

	/**
	 * 是否正确：1正确 0错误（简答题批阅前为NULL）
	*/

	private Integer isCorrect;

	/**
	 * 本题得分（客观题自动写入，主观题批阅后写入）
	*/

	private BigDecimal scoreObtained;

	/**
	 * 判分方式：1系统自动 2人工批阅
	*/

	private Integer gradeType;

	/**
	 * 批阅人ID（sys_user.user_id，人工批阅时有值）
	*/

	private Long graderId;

	/**
	 * 批阅时间
	*/

	private Date gradeTime;

	private String gradeTimeStart;

	private String gradeTimeEnd;

	/**
	 * 批阅评语（简答题）
	*/

	private String teacherComment;

	private String teacherCommentFuzzy;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;

	/**
	 * 更新时间
	*/

	private Date updateTime;

	private String updateTimeStart;

	private String updateTimeEnd;


	public void setAnswerId(String answerId) {
		this.answerId = answerId;
	}

	public String getAnswerId() {
		return answerId;
	}

	public void setSubmitId(String submitId) {
		this.submitId = submitId;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setPaperQuestionId(String paperQuestionId) {
		this.paperQuestionId = paperQuestionId;
	}

	public String getPaperQuestionId() {
		return paperQuestionId;
	}

	public void setQuestionId(String questionId) {
		this.questionId = questionId;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionType(Integer questionType) {
		this.questionType = questionType;
	}

	public Integer getQuestionType() {
		return questionType;
	}

	public void setQuestionNo(Integer questionNo) {
		this.questionNo = questionNo;
	}

	public Integer getQuestionNo() {
		return questionNo;
	}

	public void setQuestionScore(BigDecimal questionScore) {
		this.questionScore = questionScore;
	}

	public BigDecimal getQuestionScore() {
		return questionScore;
	}

	public void setStudentAnswer(String studentAnswer) {
		this.studentAnswer = studentAnswer;
	}

	public String getStudentAnswer() {
		return studentAnswer;
	}

	public void setCorrectAnswer(String correctAnswer) {
		this.correctAnswer = correctAnswer;
	}

	public String getCorrectAnswer() {
		return correctAnswer;
	}

	public void setIsCorrect(Integer isCorrect) {
		this.isCorrect = isCorrect;
	}

	public Integer getIsCorrect() {
		return isCorrect;
	}

	public void setScoreObtained(BigDecimal scoreObtained) {
		this.scoreObtained = scoreObtained;
	}

	public BigDecimal getScoreObtained() {
		return scoreObtained;
	}

	public void setGradeType(Integer gradeType) {
		this.gradeType = gradeType;
	}

	public Integer getGradeType() {
		return gradeType;
	}

	public void setGraderId(Long graderId) {
		this.graderId = graderId;
	}

	public Long getGraderId() {
		return graderId;
	}

	public void setGradeTime(Date gradeTime) {
		this.gradeTime = gradeTime;
	}

	public Date getGradeTime() {
		return gradeTime;
	}

	public void setTeacherComment(String teacherComment) {
		this.teacherComment = teacherComment;
	}

	public String getTeacherComment() {
		return teacherComment;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setAnswerIdFuzzy(String answerIdFuzzy) {
		this.answerIdFuzzy = answerIdFuzzy;
	}

	public String getAnswerIdFuzzy() {
		return answerIdFuzzy;
	}

	public void setSubmitIdFuzzy(String submitIdFuzzy) {
		this.submitIdFuzzy = submitIdFuzzy;
	}

	public String getSubmitIdFuzzy() {
		return submitIdFuzzy;
	}

	public void setPaperQuestionIdFuzzy(String paperQuestionIdFuzzy) {
		this.paperQuestionIdFuzzy = paperQuestionIdFuzzy;
	}

	public String getPaperQuestionIdFuzzy() {
		return paperQuestionIdFuzzy;
	}

	public void setQuestionIdFuzzy(String questionIdFuzzy) {
		this.questionIdFuzzy = questionIdFuzzy;
	}

	public String getQuestionIdFuzzy() {
		return questionIdFuzzy;
	}

	public void setStudentAnswerFuzzy(String studentAnswerFuzzy) {
		this.studentAnswerFuzzy = studentAnswerFuzzy;
	}

	public String getStudentAnswerFuzzy() {
		return studentAnswerFuzzy;
	}

	public void setCorrectAnswerFuzzy(String correctAnswerFuzzy) {
		this.correctAnswerFuzzy = correctAnswerFuzzy;
	}

	public String getCorrectAnswerFuzzy() {
		return correctAnswerFuzzy;
	}

	public void setGradeTimeStart(String gradeTimeStart) {
		this.gradeTimeStart = gradeTimeStart;
	}

	public String getGradeTimeStart() {
		return gradeTimeStart;
	}

	public void setGradeTimeEnd(String gradeTimeEnd) {
		this.gradeTimeEnd = gradeTimeEnd;
	}

	public String getGradeTimeEnd() {
		return gradeTimeEnd;
	}

	public void setTeacherCommentFuzzy(String teacherCommentFuzzy) {
		this.teacherCommentFuzzy = teacherCommentFuzzy;
	}

	public String getTeacherCommentFuzzy() {
		return teacherCommentFuzzy;
	}

	public void setCreateTimeStart(String createTimeStart) {
		this.createTimeStart = createTimeStart;
	}

	public String getCreateTimeStart() {
		return createTimeStart;
	}

	public void setCreateTimeEnd(String createTimeEnd) {
		this.createTimeEnd = createTimeEnd;
	}

	public String getCreateTimeEnd() {
		return createTimeEnd;
	}

	public void setUpdateTimeStart(String updateTimeStart) {
		this.updateTimeStart = updateTimeStart;
	}

	public String getUpdateTimeStart() {
		return updateTimeStart;
	}

	public void setUpdateTimeEnd(String updateTimeEnd) {
		this.updateTimeEnd = updateTimeEnd;
	}

	public String getUpdateTimeEnd() {
		return updateTimeEnd;
	}

}
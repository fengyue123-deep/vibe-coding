package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 学生答题明细表（含自动/人工判分）
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmitAnswer implements Serializable{
	/**
	 * 答题明细ID（UUID）
	*/

	private String answerId;
	/**
	 * 提交ID（paper_submit.submit_id）
	*/

	private String submitId;
	/**
	 * 试卷题目关联ID（paper_question.paper_question_id）
	*/

	private String paperQuestionId;
	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;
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
	/**
	 * 参考答案快照（question_info.answer）
	*/

	private String correctAnswer;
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

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date gradeTime;
	/**
	 * 批阅评语（简答题）
	*/

	private String teacherComment;
	/**
	 * 创建时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;
	/**
	 * 更新时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date updateTime;

	public void setAnswerId(String answer_id) {
		this.answerId = answer_id;
	}

	public String getAnswerId() {
		return answerId;
	}

	public void setSubmitId(String submit_id) {
		this.submitId = submit_id;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setPaperQuestionId(String paper_question_id) {
		this.paperQuestionId = paper_question_id;
	}

	public String getPaperQuestionId() {
		return paperQuestionId;
	}

	public void setQuestionId(String question_id) {
		this.questionId = question_id;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionType(Integer question_type) {
		this.questionType = question_type;
	}

	public Integer getQuestionType() {
		return questionType;
	}

	public void setQuestionNo(Integer question_no) {
		this.questionNo = question_no;
	}

	public Integer getQuestionNo() {
		return questionNo;
	}

	public void setQuestionScore(BigDecimal question_score) {
		this.questionScore = question_score;
	}

	public BigDecimal getQuestionScore() {
		return questionScore;
	}

	public void setStudentAnswer(String student_answer) {
		this.studentAnswer = student_answer;
	}

	public String getStudentAnswer() {
		return studentAnswer;
	}

	public void setCorrectAnswer(String correct_answer) {
		this.correctAnswer = correct_answer;
	}

	public String getCorrectAnswer() {
		return correctAnswer;
	}

	public void setIsCorrect(Integer is_correct) {
		this.isCorrect = is_correct;
	}

	public Integer getIsCorrect() {
		return isCorrect;
	}

	public void setScoreObtained(BigDecimal score_obtained) {
		this.scoreObtained = score_obtained;
	}

	public BigDecimal getScoreObtained() {
		return scoreObtained;
	}

	public void setGradeType(Integer grade_type) {
		this.gradeType = grade_type;
	}

	public Integer getGradeType() {
		return gradeType;
	}

	public void setGraderId(Long grader_id) {
		this.graderId = grader_id;
	}

	public Long getGraderId() {
		return graderId;
	}

	public void setGradeTime(Date grade_time) {
		this.gradeTime = grade_time;
	}

	public Date getGradeTime() {
		return gradeTime;
	}

	public void setTeacherComment(String teacher_comment) {
		this.teacherComment = teacher_comment;
	}

	public String getTeacherComment() {
		return teacherComment;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setUpdateTime(Date update_time) {
		this.updateTime = update_time;
	}

	public Date getUpdateTime() {
		return updateTime;
	}
	@Override
	public String toString() {
		return "PaperSubmitAnswer { "+"答题明细ID（UUID）="+(answerId == null ? "空" : answerId)+",提交ID（paper_submit.submit_id）="+(submitId == null ? "空" : submitId)+",试卷题目关联ID（paper_question.paper_question_id）="+(paperQuestionId == null ? "空" : paperQuestionId)+",题目ID（question_info.question_id）="+(questionId == null ? "空" : questionId)+",题型快照：1单选 2多选 3判断 4简答="+(questionType == null ? "空" : questionType)+",题号（卷内顺序）="+(questionNo == null ? "空" : questionNo)+",本卷该题满分（paper_question.score 快照）="+(questionScore == null ? "空" : questionScore)+",学生答案：选择存选项标识(A / A,C，多选升序逗号分隔)；判断存 正确/错误；简答存文本="+(studentAnswer == null ? "空" : studentAnswer)+",参考答案快照（question_info.answer）="+(correctAnswer == null ? "空" : correctAnswer)+",是否正确：1正确 0错误（简答题批阅前为NULL）="+(isCorrect == null ? "空" : isCorrect)+",本题得分（客观题自动写入，主观题批阅后写入）="+(scoreObtained == null ? "空" : scoreObtained)+",判分方式：1系统自动 2人工批阅="+(gradeType == null ? "空" : gradeType)+",批阅人ID（sys_user.user_id，人工批阅时有值）="+(graderId == null ? "空" : graderId)+",批阅时间="+(gradeTime == null ? "空" : DateUtils.format(gradeTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",批阅评语（简答题）="+(teacherComment == null ? "空" : teacherComment)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
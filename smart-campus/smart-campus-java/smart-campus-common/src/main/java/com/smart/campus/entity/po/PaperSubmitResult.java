package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 作答结果表（考试结果信息/成绩汇总）
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmitResult implements Serializable{
	/**
	 * 结果ID（UUID）
	*/

	private String resultId;
	/**
	 * 提交ID（paper_submit.submit_id）
	*/

	private String submitId;
	/**
	 * 学生ID（student.user_id，冗余便于成绩统计/排行）
	*/

	private Long studentId;
	/**
	 * 试卷ID（paper_info.paper_id，冗余）
	*/

	private String paperId;
	/**
	 * 试卷总分（提交时快照）
	*/

	private BigDecimal totalScore;
	/**
	 * 客观题得分（单选/多选/判断自动判分汇总）
	*/

	private BigDecimal objectiveScore;
	/**
	 * 主观题得分（简答人工批阅汇总）
	*/

	private BigDecimal subjectiveScore;
	/**
	 * 最终得分=客观题得分+主观题得分
	*/

	private BigDecimal score;
	/**
	 * 及格分（提交时快照，0表示不设）
	*/

	private BigDecimal passScore;
	/**
	 * 是否及格：1及格 0不及格（批阅完成前为NULL）
	*/

	private Integer isPass;
	/**
	 * 客观题答对题数
	*/

	private Integer correctCount;
	/**
	 * 客观题答错题数
	*/

	private Integer wrongCount;
	/**
	 * 简答题总数
	*/

	private Integer subjectiveTotal;
	/**
	 * 未批阅简答题数（0表示主观题已批阅完）
	*/

	private Integer subjectivePending;
	/**
	 * 最后批阅人ID（sys_user.user_id）
	*/

	private Long gradedBy;
	/**
	 * 批阅完成时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date gradedTime;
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

	public void setResultId(String result_id) {
		this.resultId = result_id;
	}

	public String getResultId() {
		return resultId;
	}

	public void setSubmitId(String submit_id) {
		this.submitId = submit_id;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setStudentId(Long student_id) {
		this.studentId = student_id;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setPaperId(String paper_id) {
		this.paperId = paper_id;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setTotalScore(BigDecimal total_score) {
		this.totalScore = total_score;
	}

	public BigDecimal getTotalScore() {
		return totalScore;
	}

	public void setObjectiveScore(BigDecimal objective_score) {
		this.objectiveScore = objective_score;
	}

	public BigDecimal getObjectiveScore() {
		return objectiveScore;
	}

	public void setSubjectiveScore(BigDecimal subjective_score) {
		this.subjectiveScore = subjective_score;
	}

	public BigDecimal getSubjectiveScore() {
		return subjectiveScore;
	}

	public void setScore(BigDecimal score) {
		this.score = score;
	}

	public BigDecimal getScore() {
		return score;
	}

	public void setPassScore(BigDecimal pass_score) {
		this.passScore = pass_score;
	}

	public BigDecimal getPassScore() {
		return passScore;
	}

	public void setIsPass(Integer is_pass) {
		this.isPass = is_pass;
	}

	public Integer getIsPass() {
		return isPass;
	}

	public void setCorrectCount(Integer correct_count) {
		this.correctCount = correct_count;
	}

	public Integer getCorrectCount() {
		return correctCount;
	}

	public void setWrongCount(Integer wrong_count) {
		this.wrongCount = wrong_count;
	}

	public Integer getWrongCount() {
		return wrongCount;
	}

	public void setSubjectiveTotal(Integer subjective_total) {
		this.subjectiveTotal = subjective_total;
	}

	public Integer getSubjectiveTotal() {
		return subjectiveTotal;
	}

	public void setSubjectivePending(Integer subjective_pending) {
		this.subjectivePending = subjective_pending;
	}

	public Integer getSubjectivePending() {
		return subjectivePending;
	}

	public void setGradedBy(Long graded_by) {
		this.gradedBy = graded_by;
	}

	public Long getGradedBy() {
		return gradedBy;
	}

	public void setGradedTime(Date graded_time) {
		this.gradedTime = graded_time;
	}

	public Date getGradedTime() {
		return gradedTime;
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
		return "PaperSubmitResult { "+"结果ID（UUID）="+(resultId == null ? "空" : resultId)+",提交ID（paper_submit.submit_id）="+(submitId == null ? "空" : submitId)+",学生ID（student.user_id，冗余便于成绩统计/排行）="+(studentId == null ? "空" : studentId)+",试卷ID（paper_info.paper_id，冗余）="+(paperId == null ? "空" : paperId)+",试卷总分（提交时快照）="+(totalScore == null ? "空" : totalScore)+",客观题得分（单选/多选/判断自动判分汇总）="+(objectiveScore == null ? "空" : objectiveScore)+",主观题得分（简答人工批阅汇总）="+(subjectiveScore == null ? "空" : subjectiveScore)+",最终得分=客观题得分+主观题得分="+(score == null ? "空" : score)+",及格分（提交时快照，0表示不设）="+(passScore == null ? "空" : passScore)+",是否及格：1及格 0不及格（批阅完成前为NULL）="+(isPass == null ? "空" : isPass)+",客观题答对题数="+(correctCount == null ? "空" : correctCount)+",客观题答错题数="+(wrongCount == null ? "空" : wrongCount)+",简答题总数="+(subjectiveTotal == null ? "空" : subjectiveTotal)+",未批阅简答题数（0表示主观题已批阅完）="+(subjectivePending == null ? "空" : subjectivePending)+",最后批阅人ID（sys_user.user_id）="+(gradedBy == null ? "空" : gradedBy)+",批阅完成时间="+(gradedTime == null ? "空" : DateUtils.format(gradedTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
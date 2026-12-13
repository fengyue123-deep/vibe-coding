package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 作答结果表（考试结果信息/成绩汇总）查询对象
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmitResultQuery extends BaseParam {
	/**
	 * 结果ID（UUID）
	*/

	private String resultId;

	private String resultIdFuzzy;

	/**
	 * 提交ID（paper_submit.submit_id）
	*/

	private String submitId;

	private String submitIdFuzzy;

	/**
	 * 学生ID（student.user_id，冗余便于成绩统计/排行）
	*/

	private Long studentId;

	/**
	 * 试卷ID（paper_info.paper_id，冗余）
	*/

	private String paperId;

	private String paperIdFuzzy;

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

	private Date gradedTime;

	private String gradedTimeStart;

	private String gradedTimeEnd;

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


	public void setResultId(String resultId) {
		this.resultId = resultId;
	}

	public String getResultId() {
		return resultId;
	}

	public void setSubmitId(String submitId) {
		this.submitId = submitId;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setPaperId(String paperId) {
		this.paperId = paperId;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setTotalScore(BigDecimal totalScore) {
		this.totalScore = totalScore;
	}

	public BigDecimal getTotalScore() {
		return totalScore;
	}

	public void setObjectiveScore(BigDecimal objectiveScore) {
		this.objectiveScore = objectiveScore;
	}

	public BigDecimal getObjectiveScore() {
		return objectiveScore;
	}

	public void setSubjectiveScore(BigDecimal subjectiveScore) {
		this.subjectiveScore = subjectiveScore;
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

	public void setPassScore(BigDecimal passScore) {
		this.passScore = passScore;
	}

	public BigDecimal getPassScore() {
		return passScore;
	}

	public void setIsPass(Integer isPass) {
		this.isPass = isPass;
	}

	public Integer getIsPass() {
		return isPass;
	}

	public void setCorrectCount(Integer correctCount) {
		this.correctCount = correctCount;
	}

	public Integer getCorrectCount() {
		return correctCount;
	}

	public void setWrongCount(Integer wrongCount) {
		this.wrongCount = wrongCount;
	}

	public Integer getWrongCount() {
		return wrongCount;
	}

	public void setSubjectiveTotal(Integer subjectiveTotal) {
		this.subjectiveTotal = subjectiveTotal;
	}

	public Integer getSubjectiveTotal() {
		return subjectiveTotal;
	}

	public void setSubjectivePending(Integer subjectivePending) {
		this.subjectivePending = subjectivePending;
	}

	public Integer getSubjectivePending() {
		return subjectivePending;
	}

	public void setGradedBy(Long gradedBy) {
		this.gradedBy = gradedBy;
	}

	public Long getGradedBy() {
		return gradedBy;
	}

	public void setGradedTime(Date gradedTime) {
		this.gradedTime = gradedTime;
	}

	public Date getGradedTime() {
		return gradedTime;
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

	public void setResultIdFuzzy(String resultIdFuzzy) {
		this.resultIdFuzzy = resultIdFuzzy;
	}

	public String getResultIdFuzzy() {
		return resultIdFuzzy;
	}

	public void setSubmitIdFuzzy(String submitIdFuzzy) {
		this.submitIdFuzzy = submitIdFuzzy;
	}

	public String getSubmitIdFuzzy() {
		return submitIdFuzzy;
	}

	public void setPaperIdFuzzy(String paperIdFuzzy) {
		this.paperIdFuzzy = paperIdFuzzy;
	}

	public String getPaperIdFuzzy() {
		return paperIdFuzzy;
	}

	public void setGradedTimeStart(String gradedTimeStart) {
		this.gradedTimeStart = gradedTimeStart;
	}

	public String getGradedTimeStart() {
		return gradedTimeStart;
	}

	public void setGradedTimeEnd(String gradedTimeEnd) {
		this.gradedTimeEnd = gradedTimeEnd;
	}

	public String getGradedTimeEnd() {
		return gradedTimeEnd;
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
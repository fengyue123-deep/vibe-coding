package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 试卷信息表（课后习题/考试试卷）查询对象
 * @author: FengYue
 * @date: 2026/11/18
 */
public class PaperInfoQuery extends BaseParam {
	/**
	 * 试卷ID（UUID）
	*/

	private String paperId;

	private String paperIdFuzzy;

	/**
	 * 试卷名称
	*/

	private String paperName;

	private String paperNameFuzzy;

	/**
	 * 试卷类型：1课后习题 2考试试卷
	*/

	private Integer paperType;

	/**
	 * 试卷说明/做题要求
	*/

	private String description;

	private String descriptionFuzzy;

	/**
	 * 试卷总分（卷内题目分值合计）
	*/

	private BigDecimal totalScore;

	/**
	 * 题目数量（冗余统计，保存时重算）
	*/

	private Integer questionCount;

	/**
	 * 考试时长（分钟，0表示不限时；课后习题一般为0）
	*/

	private Integer duration;

	/**
	 * 及格分（考试试卷使用，0表示不设）
	*/

	private BigDecimal passScore;

	/**
	 * 创建人ID（sys_user.user_id）
	*/

	private Long creatorId;

	/**
	 * 状态：1正常 0停用
	*/

	private Integer status;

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


	public void setPaperId(String paperId) {
		this.paperId = paperId;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setPaperName(String paperName) {
		this.paperName = paperName;
	}

	public String getPaperName() {
		return paperName;
	}

	public void setPaperType(Integer paperType) {
		this.paperType = paperType;
	}

	public Integer getPaperType() {
		return paperType;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public void setTotalScore(BigDecimal totalScore) {
		this.totalScore = totalScore;
	}

	public BigDecimal getTotalScore() {
		return totalScore;
	}

	public void setQuestionCount(Integer questionCount) {
		this.questionCount = questionCount;
	}

	public Integer getQuestionCount() {
		return questionCount;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setPassScore(BigDecimal passScore) {
		this.passScore = passScore;
	}

	public BigDecimal getPassScore() {
		return passScore;
	}

	public void setCreatorId(Long creatorId) {
		this.creatorId = creatorId;
	}

	public Long getCreatorId() {
		return creatorId;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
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

	public void setPaperIdFuzzy(String paperIdFuzzy) {
		this.paperIdFuzzy = paperIdFuzzy;
	}

	public String getPaperIdFuzzy() {
		return paperIdFuzzy;
	}

	public void setPaperNameFuzzy(String paperNameFuzzy) {
		this.paperNameFuzzy = paperNameFuzzy;
	}

	public String getPaperNameFuzzy() {
		return paperNameFuzzy;
	}

	public void setDescriptionFuzzy(String descriptionFuzzy) {
		this.descriptionFuzzy = descriptionFuzzy;
	}

	public String getDescriptionFuzzy() {
		return descriptionFuzzy;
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
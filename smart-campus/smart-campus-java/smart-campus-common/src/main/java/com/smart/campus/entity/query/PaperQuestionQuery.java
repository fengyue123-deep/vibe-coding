package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 试卷题目关联表查询对象
 * @author: FengYue
 * @date: 2026/11/18
 */
public class PaperQuestionQuery extends BaseParam {
	/**
	 * 主键
	*/

	private String paperQuestionId;

	private String paperQuestionIdFuzzy;

	/**
	 * 父ID
	*/

	private String parentPaperQuestionId;

	private String parentPaperQuestionIdFuzzy;

	/**
	 * 试卷ID（paper_info.paper_id）
	*/

	private String paperId;

	private String paperIdFuzzy;

	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;

	private String questionIdFuzzy;

	/**
	 * 题号（卷内顺序，从1开始）
	*/

	private Integer questionNo;

	/**
	 * 本卷该题分值（默认取 question_info.default_score，可调整）
	*/

	private BigDecimal score;

	/**
	 * 题目排序
	*/

	private Integer sortOrder;

	/**
	 * 分组名称
	*/

	private String groupName;

	private String groupNameFuzzy;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


	public void setPaperQuestionId(String paperQuestionId) {
		this.paperQuestionId = paperQuestionId;
	}

	public String getPaperQuestionId() {
		return paperQuestionId;
	}

	public void setParentPaperQuestionId(String parentPaperQuestionId) {
		this.parentPaperQuestionId = parentPaperQuestionId;
	}

	public String getParentPaperQuestionId() {
		return parentPaperQuestionId;
	}

	public void setPaperId(String paperId) {
		this.paperId = paperId;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setQuestionId(String questionId) {
		this.questionId = questionId;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionNo(Integer questionNo) {
		this.questionNo = questionNo;
	}

	public Integer getQuestionNo() {
		return questionNo;
	}

	public void setScore(BigDecimal score) {
		this.score = score;
	}

	public BigDecimal getScore() {
		return score;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setPaperQuestionIdFuzzy(String paperQuestionIdFuzzy) {
		this.paperQuestionIdFuzzy = paperQuestionIdFuzzy;
	}

	public String getPaperQuestionIdFuzzy() {
		return paperQuestionIdFuzzy;
	}

	public void setParentPaperQuestionIdFuzzy(String parentPaperQuestionIdFuzzy) {
		this.parentPaperQuestionIdFuzzy = parentPaperQuestionIdFuzzy;
	}

	public String getParentPaperQuestionIdFuzzy() {
		return parentPaperQuestionIdFuzzy;
	}

	public void setPaperIdFuzzy(String paperIdFuzzy) {
		this.paperIdFuzzy = paperIdFuzzy;
	}

	public String getPaperIdFuzzy() {
		return paperIdFuzzy;
	}

	public void setQuestionIdFuzzy(String questionIdFuzzy) {
		this.questionIdFuzzy = questionIdFuzzy;
	}

	public String getQuestionIdFuzzy() {
		return questionIdFuzzy;
	}

	public void setGroupNameFuzzy(String groupNameFuzzy) {
		this.groupNameFuzzy = groupNameFuzzy;
	}

	public String getGroupNameFuzzy() {
		return groupNameFuzzy;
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

}
package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 题目选项表查询对象
 * @author: FengYue
 * @date: 2026/11/18
 */
public class QuestionOptionQuery extends BaseParam {
	/**
	 * 选项ID(UUID)
	*/

	private String optionId;

	private String optionIdFuzzy;

	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;

	private String questionIdFuzzy;

	/**
	 * 选项内容
	*/

	private String optionContent;

	private String optionContentFuzzy;

	/**
	 * 选项标识：A/B/C/D…
	*/

	private String optionLabel;

	private String optionLabelFuzzy;

	/**
	 * 是否正确项：1是 0否
	*/

	private Integer isCorrect;

	/**
	 * 排序
	*/

	private Integer sortOrder;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


	public void setOptionId(String optionId) {
		this.optionId = optionId;
	}

	public String getOptionId() {
		return optionId;
	}

	public void setQuestionId(String questionId) {
		this.questionId = questionId;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setOptionContent(String optionContent) {
		this.optionContent = optionContent;
	}

	public String getOptionContent() {
		return optionContent;
	}

	public void setOptionLabel(String optionLabel) {
		this.optionLabel = optionLabel;
	}

	public String getOptionLabel() {
		return optionLabel;
	}

	public void setIsCorrect(Integer isCorrect) {
		this.isCorrect = isCorrect;
	}

	public Integer getIsCorrect() {
		return isCorrect;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setOptionIdFuzzy(String optionIdFuzzy) {
		this.optionIdFuzzy = optionIdFuzzy;
	}

	public String getOptionIdFuzzy() {
		return optionIdFuzzy;
	}

	public void setQuestionIdFuzzy(String questionIdFuzzy) {
		this.questionIdFuzzy = questionIdFuzzy;
	}

	public String getQuestionIdFuzzy() {
		return questionIdFuzzy;
	}

	public void setOptionContentFuzzy(String optionContentFuzzy) {
		this.optionContentFuzzy = optionContentFuzzy;
	}

	public String getOptionContentFuzzy() {
		return optionContentFuzzy;
	}

	public void setOptionLabelFuzzy(String optionLabelFuzzy) {
		this.optionLabelFuzzy = optionLabelFuzzy;
	}

	public String getOptionLabelFuzzy() {
		return optionLabelFuzzy;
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
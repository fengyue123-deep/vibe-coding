package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 题目选项表
 * @author: FengYue
 * @date: 2026/11/18
 */
public class QuestionOption implements Serializable{
	/**
	 * 选项ID(UUID)
	*/

	private String optionId;
	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;
	/**
	 * 选项内容
	*/

	private String optionContent;
	/**
	 * 选项标识：A/B/C/D…
	*/

	private String optionLabel;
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

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	public void setOptionId(String option_id) {
		this.optionId = option_id;
	}

	public String getOptionId() {
		return optionId;
	}

	public void setQuestionId(String question_id) {
		this.questionId = question_id;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setOptionContent(String option_content) {
		this.optionContent = option_content;
	}

	public String getOptionContent() {
		return optionContent;
	}

	public void setOptionLabel(String option_label) {
		this.optionLabel = option_label;
	}

	public String getOptionLabel() {
		return optionLabel;
	}

	public void setIsCorrect(Integer is_correct) {
		this.isCorrect = is_correct;
	}

	public Integer getIsCorrect() {
		return isCorrect;
	}

	public void setSortOrder(Integer sort_order) {
		this.sortOrder = sort_order;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "QuestionOption { "+"选项ID(UUID)="+(optionId == null ? "空" : optionId)+",题目ID（question_info.question_id）="+(questionId == null ? "空" : questionId)+",选项内容="+(optionContent == null ? "空" : optionContent)+",选项标识：A/B/C/D…="+(optionLabel == null ? "空" : optionLabel)+",是否正确项：1是 0否="+(isCorrect == null ? "空" : isCorrect)+",排序="+(sortOrder == null ? "空" : sortOrder)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 试卷题目关联表
 * @author: FengYue
 * @date: 2026/11/18
 */
public class PaperQuestion implements Serializable{
	/**
	 * 主键
	*/

	private String paperQuestionId;
	/**
	 * 父ID
	*/

	private String parentPaperQuestionId;
	/**
	 * 试卷ID（paper_info.paper_id）
	*/

	private String paperId;
	/**
	 * 题目ID（question_info.question_id）
	*/

	private String questionId;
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
	/**
	 * 创建时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	public void setPaperQuestionId(String paper_question_id) {
		this.paperQuestionId = paper_question_id;
	}

	public String getPaperQuestionId() {
		return paperQuestionId;
	}

	public void setParentPaperQuestionId(String parent_paper_question_id) {
		this.parentPaperQuestionId = parent_paper_question_id;
	}

	public String getParentPaperQuestionId() {
		return parentPaperQuestionId;
	}

	public void setPaperId(String paper_id) {
		this.paperId = paper_id;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setQuestionId(String question_id) {
		this.questionId = question_id;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionNo(Integer question_no) {
		this.questionNo = question_no;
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

	public void setSortOrder(Integer sort_order) {
		this.sortOrder = sort_order;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setGroupName(String group_name) {
		this.groupName = group_name;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "PaperQuestion { "+"主键="+(paperQuestionId == null ? "空" : paperQuestionId)+",父ID="+(parentPaperQuestionId == null ? "空" : parentPaperQuestionId)+",试卷ID（paper_info.paper_id）="+(paperId == null ? "空" : paperId)+",题目ID（question_info.question_id）="+(questionId == null ? "空" : questionId)+",题号（卷内顺序，从1开始）="+(questionNo == null ? "空" : questionNo)+",本卷该题分值（默认取 question_info.default_score，可调整）="+(score == null ? "空" : score)+",题目排序="+(sortOrder == null ? "空" : sortOrder)+",分组名称="+(groupName == null ? "空" : groupName)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 习题信息表
 * @author: FengYue
 * @date: 2026/11/18
 */
public class QuestionInfo implements Serializable{
	/**
	 * 题目ID（UUID）
	*/

	private String questionId;
	/**
	 * 题目类型：1单选题 2多选题 3判断题 4简答题
	*/

	private Integer questionType;
	/**
	 * 题干内容
	*/

	private String questionContent;
	/**
	 * 参考答案：单选存选项标识（如A）；多选存英文逗号分隔的选项标识（如A,C）；判断库存“正确/错误”；填空、简答存参考答案文本
	*/

	private String answer;
	/**
	 * 答案解析
	*/

	private String analysis;
	/**
	 * 难度：1简单 2中等 3困难
	*/

	private Integer difficulty;
	/**
	 * 默认分值（组卷时作为初始分值）
	*/

	private BigDecimal defaultScore;
	/**
	 * 知识点/标签，多个用英文逗号分隔
	*/

	private String knowledgePoint;
	/**
	 * 创建人ID（sys_user.user_id）
	*/

	private Long creatorId;
	/**
	 * 状态：1正常 0停用
	*/

	@JsonIgnore
	private Integer status;
	/**
	 * 排序权重
	*/

	private Integer sortOrder;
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

	public void setQuestionContent(String question_content) {
		this.questionContent = question_content;
	}

	public String getQuestionContent() {
		return questionContent;
	}

	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public String getAnswer() {
		return answer;
	}

	public void setAnalysis(String analysis) {
		this.analysis = analysis;
	}

	public String getAnalysis() {
		return analysis;
	}

	public void setDifficulty(Integer difficulty) {
		this.difficulty = difficulty;
	}

	public Integer getDifficulty() {
		return difficulty;
	}

	public void setDefaultScore(BigDecimal default_score) {
		this.defaultScore = default_score;
	}

	public BigDecimal getDefaultScore() {
		return defaultScore;
	}

	public void setKnowledgePoint(String knowledge_point) {
		this.knowledgePoint = knowledge_point;
	}

	public String getKnowledgePoint() {
		return knowledgePoint;
	}

	public void setCreatorId(Long creator_id) {
		this.creatorId = creator_id;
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

	public void setUpdateTime(Date update_time) {
		this.updateTime = update_time;
	}

	public Date getUpdateTime() {
		return updateTime;
	}
	@Override
	public String toString() {
		return "QuestionInfo { "+"题目ID（UUID）="+(questionId == null ? "空" : questionId)+",题目类型：1单选题 2多选题 3判断题 4简答题="+(questionType == null ? "空" : questionType)+",题干内容="+(questionContent == null ? "空" : questionContent)+",参考答案：单选存选项标识（如A）；多选存英文逗号分隔的选项标识（如A,C）；判断库存“正确/错误”；填空、简答存参考答案文本="+(answer == null ? "空" : answer)+",答案解析="+(analysis == null ? "空" : analysis)+",难度：1简单 2中等 3困难="+(difficulty == null ? "空" : difficulty)+",默认分值（组卷时作为初始分值）="+(defaultScore == null ? "空" : defaultScore)+",知识点/标签，多个用英文逗号分隔="+(knowledgePoint == null ? "空" : knowledgePoint)+",创建人ID（sys_user.user_id）="+(creatorId == null ? "空" : creatorId)+",状态：1正常 0停用="+(status == null ? "空" : status)+",排序权重="+(sortOrder == null ? "空" : sortOrder)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
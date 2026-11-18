package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 习题信息表查询对象
 * @author: FengYue
 * @date: 2026/11/18
 */
public class QuestionInfoQuery extends BaseParam {
	/**
	 * 题目ID（UUID）
	*/

	private String questionId;

	private String questionIdFuzzy;

	/**
	 * 题目类型：1单选题 2多选题 3判断题 4简答题
	*/

	private Integer questionType;

	/**
	 * 题干内容
	*/

	private String questionContent;

	private String questionContentFuzzy;

	/**
	 * 参考答案：单选存选项标识（如A）；多选存英文逗号分隔的选项标识（如A,C）；判断库存“正确/错误”；填空、简答存参考答案文本
	*/

	private String answer;

	private String answerFuzzy;

	/**
	 * 答案解析
	*/

	private String analysis;

	private String analysisFuzzy;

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

	private String knowledgePointFuzzy;

	/**
	 * 创建人ID（sys_user.user_id）
	*/

	private Long creatorId;

	/**
	 * 状态：1正常 0停用
	*/

	private Integer status;

	/**
	 * 排序权重
	*/

	private Integer sortOrder;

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

	public void setQuestionContent(String questionContent) {
		this.questionContent = questionContent;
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

	public void setDefaultScore(BigDecimal defaultScore) {
		this.defaultScore = defaultScore;
	}

	public BigDecimal getDefaultScore() {
		return defaultScore;
	}

	public void setKnowledgePoint(String knowledgePoint) {
		this.knowledgePoint = knowledgePoint;
	}

	public String getKnowledgePoint() {
		return knowledgePoint;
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

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setQuestionIdFuzzy(String questionIdFuzzy) {
		this.questionIdFuzzy = questionIdFuzzy;
	}

	public String getQuestionIdFuzzy() {
		return questionIdFuzzy;
	}

	public void setQuestionContentFuzzy(String questionContentFuzzy) {
		this.questionContentFuzzy = questionContentFuzzy;
	}

	public String getQuestionContentFuzzy() {
		return questionContentFuzzy;
	}

	public void setAnswerFuzzy(String answerFuzzy) {
		this.answerFuzzy = answerFuzzy;
	}

	public String getAnswerFuzzy() {
		return answerFuzzy;
	}

	public void setAnalysisFuzzy(String analysisFuzzy) {
		this.analysisFuzzy = analysisFuzzy;
	}

	public String getAnalysisFuzzy() {
		return analysisFuzzy;
	}

	public void setKnowledgePointFuzzy(String knowledgePointFuzzy) {
		this.knowledgePointFuzzy = knowledgePointFuzzy;
	}

	public String getKnowledgePointFuzzy() {
		return knowledgePointFuzzy;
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
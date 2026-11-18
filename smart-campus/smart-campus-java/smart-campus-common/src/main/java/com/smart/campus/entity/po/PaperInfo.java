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
 * @Description: 试卷信息表（课后习题/考试试卷）
 * @author: FengYue
 * @date: 2026/11/18
 */
public class PaperInfo implements Serializable{
	/**
	 * 试卷ID（UUID）
	*/

	private String paperId;
	/**
	 * 试卷名称
	*/

	private String paperName;
	/**
	 * 试卷类型：1课后习题 2考试试卷
	*/

	private Integer paperType;
	/**
	 * 试卷说明/做题要求
	*/

	private String description;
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

	@JsonIgnore
	private Integer status;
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

	public void setPaperId(String paper_id) {
		this.paperId = paper_id;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setPaperName(String paper_name) {
		this.paperName = paper_name;
	}

	public String getPaperName() {
		return paperName;
	}

	public void setPaperType(Integer paper_type) {
		this.paperType = paper_type;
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

	public void setTotalScore(BigDecimal total_score) {
		this.totalScore = total_score;
	}

	public BigDecimal getTotalScore() {
		return totalScore;
	}

	public void setQuestionCount(Integer question_count) {
		this.questionCount = question_count;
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

	public void setPassScore(BigDecimal pass_score) {
		this.passScore = pass_score;
	}

	public BigDecimal getPassScore() {
		return passScore;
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
		return "PaperInfo { "+"试卷ID（UUID）="+(paperId == null ? "空" : paperId)+",试卷名称="+(paperName == null ? "空" : paperName)+",试卷类型：1课后习题 2考试试卷="+(paperType == null ? "空" : paperType)+",试卷说明/做题要求="+(description == null ? "空" : description)+",试卷总分（卷内题目分值合计）="+(totalScore == null ? "空" : totalScore)+",题目数量（冗余统计，保存时重算）="+(questionCount == null ? "空" : questionCount)+",考试时长（分钟，0表示不限时；课后习题一般为0）="+(duration == null ? "空" : duration)+",及格分（考试试卷使用，0表示不设）="+(passScore == null ? "空" : passScore)+",创建人ID（sys_user.user_id）="+(creatorId == null ? "空" : creatorId)+",状态：1正常 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
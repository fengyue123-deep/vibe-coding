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
 * @Description: 考试信息表
 * @author: FengYue
 * @date: 2026/11/20
 */
public class ExamInfo implements Serializable{
	/**
	 * 考试ID（UUID）
	*/

	private String examId;
	/**
	 * 考试名称
	*/

	private String examName;
	/**
	 * 所属课程ID（course_info.course_id，为空表示跨课程统考）
	*/

	private String courseId;
	/**
	 * 考试试卷ID（paper_info.paper_id，paper_type=2）
	*/

	private String paperId;
	/**
	 * 创建人ID（sys_user.user_id）
	*/

	private Long creatorId;
	/**
	 * 开考时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 截止时间（须晚于开考时间）
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
	/**
	 * 考试时长（分钟，0表示不限时）
	*/

	private Integer duration;
	/**
	 * 及格分（0表示不设）
	*/

	private BigDecimal passScore;
	/**
	 * 考试说明
	*/

	private String description;
	/**
	 * 状态：1启用 0停用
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

	public void setExamId(String exam_id) {
		this.examId = exam_id;
	}

	public String getExamId() {
		return examId;
	}

	public void setExamName(String exam_name) {
		this.examName = exam_name;
	}

	public String getExamName() {
		return examName;
	}

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setPaperId(String paper_id) {
		this.paperId = paper_id;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setCreatorId(Long creator_id) {
		this.creatorId = creator_id;
	}

	public Long getCreatorId() {
		return creatorId;
	}

	public void setStartTime(Date start_time) {
		this.startTime = start_time;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setEndTime(Date end_time) {
		this.endTime = end_time;
	}

	public Date getEndTime() {
		return endTime;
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

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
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
		return "ExamInfo { "+"考试ID（UUID）="+(examId == null ? "空" : examId)+",考试名称="+(examName == null ? "空" : examName)+",所属课程ID（course_info.course_id，为空表示跨课程统考）="+(courseId == null ? "空" : courseId)+",考试试卷ID（paper_info.paper_id，paper_type=2）="+(paperId == null ? "空" : paperId)+",创建人ID（sys_user.user_id）="+(creatorId == null ? "空" : creatorId)+",开考时间="+(startTime == null ? "空" : DateUtils.format(startTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",截止时间（须晚于开考时间）="+(endTime == null ? "空" : DateUtils.format(endTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",考试时长（分钟，0表示不限时）="+(duration == null ? "空" : duration)+",及格分（0表示不设）="+(passScore == null ? "空" : passScore)+",考试说明="+(description == null ? "空" : description)+",状态：1启用 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
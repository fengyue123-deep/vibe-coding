package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 学生学习计划表
 * @author: FengYue
 * @date: 2026/12/24
 */
public class StudentStudyPlan implements Serializable{
	/**
	 * 计划ID
	*/

	private Long planId;
	/**
	 * 学生ID（student.user_id）
	*/

	private Long studentId;
	/**
	 * 课程ID（course_info.course_id）
	*/

	private String courseId;
	/**
	 * 章节ID（course_chapter.chapter_id）；NULL 表示课程级计划
	*/

	private String chapterId;
	/**
	 * 计划学习日期
	*/

	@JsonFormat (pattern = "yyyy-MM-dd",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd")
	private Date planDate;
	/**
	 * 计划开始时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 计划结束时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
	/**
	 * 优先级：1高 2普通 3低
	*/

	private Integer priority;
	/**
	 * 计划备注
	*/

	private String remark;
	/**
	 * 完成状态：1已完成 0未完成
	*/

	private Integer completed;
	/**
	 * 完成时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date finishTime;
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

	public void setPlanId(Long plan_id) {
		this.planId = plan_id;
	}

	public Long getPlanId() {
		return planId;
	}

	public void setStudentId(Long student_id) {
		this.studentId = student_id;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterId(String chapter_id) {
		this.chapterId = chapter_id;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setPlanDate(Date plan_date) {
		this.planDate = plan_date;
	}

	public Date getPlanDate() {
		return planDate;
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

	public void setPriority(Integer priority) {
		this.priority = priority;
	}

	public Integer getPriority() {
		return priority;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRemark() {
		return remark;
	}

	public void setCompleted(Integer completed) {
		this.completed = completed;
	}

	public Integer getCompleted() {
		return completed;
	}

	public void setFinishTime(Date finish_time) {
		this.finishTime = finish_time;
	}

	public Date getFinishTime() {
		return finishTime;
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
		return "StudentStudyPlan { "+"计划ID="+(planId == null ? "空" : planId)+",学生ID（student.user_id）="+(studentId == null ? "空" : studentId)+",课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",章节ID（course_chapter.chapter_id）；NULL 表示课程级计划="+(chapterId == null ? "空" : chapterId)+",计划学习日期="+(planDate == null ? "空" : DateUtils.format(planDate, DateTimePatternEnum.YYYY_MM_DD.getPattern()))+",计划开始时间="+(startTime == null ? "空" : DateUtils.format(startTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",计划结束时间="+(endTime == null ? "空" : DateUtils.format(endTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",优先级：1高 2普通 3低="+(priority == null ? "空" : priority)+",计划备注="+(remark == null ? "空" : remark)+",完成状态：1已完成 0未完成="+(completed == null ? "空" : completed)+",完成时间="+(finishTime == null ? "空" : DateUtils.format(finishTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
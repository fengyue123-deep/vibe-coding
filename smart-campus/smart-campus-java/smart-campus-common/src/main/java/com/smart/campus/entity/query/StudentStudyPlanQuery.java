package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 学生学习计划表查询对象
 * @author: FengYue
 * @date: 2026/12/24
 */
public class StudentStudyPlanQuery extends BaseParam {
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

	private String courseIdFuzzy;

	/**
	 * 章节ID（course_chapter.chapter_id）；NULL 表示课程级计划
	*/

	private String chapterId;

	private String chapterIdFuzzy;

	/**
	 * 计划学习日期
	*/

	private Date planDate;

	private String planDateStart;

	private String planDateEnd;

	/**
	 * 计划开始时间
	*/

	private Date startTime;

	private String startTimeStart;

	private String startTimeEnd;

	/**
	 * 计划结束时间
	*/

	private Date endTime;

	private String endTimeStart;

	private String endTimeEnd;

	/**
	 * 优先级：1高 2普通 3低
	*/

	private Integer priority;

	/**
	 * 计划备注
	*/

	private String remark;

	private String remarkFuzzy;

	/**
	 * 完成状态：1已完成 0未完成
	*/

	private Integer completed;

	/**
	 * 完成时间
	*/

	private Date finishTime;

	private String finishTimeStart;

	private String finishTimeEnd;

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


	public void setPlanId(Long planId) {
		this.planId = planId;
	}

	public Long getPlanId() {
		return planId;
	}

	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterId(String chapterId) {
		this.chapterId = chapterId;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setPlanDate(Date planDate) {
		this.planDate = planDate;
	}

	public Date getPlanDate() {
		return planDate;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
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

	public void setFinishTime(Date finishTime) {
		this.finishTime = finishTime;
	}

	public Date getFinishTime() {
		return finishTime;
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

	public void setCourseIdFuzzy(String courseIdFuzzy) {
		this.courseIdFuzzy = courseIdFuzzy;
	}

	public String getCourseIdFuzzy() {
		return courseIdFuzzy;
	}

	public void setChapterIdFuzzy(String chapterIdFuzzy) {
		this.chapterIdFuzzy = chapterIdFuzzy;
	}

	public String getChapterIdFuzzy() {
		return chapterIdFuzzy;
	}

	public void setPlanDateStart(String planDateStart) {
		this.planDateStart = planDateStart;
	}

	public String getPlanDateStart() {
		return planDateStart;
	}

	public void setPlanDateEnd(String planDateEnd) {
		this.planDateEnd = planDateEnd;
	}

	public String getPlanDateEnd() {
		return planDateEnd;
	}

	public void setStartTimeStart(String startTimeStart) {
		this.startTimeStart = startTimeStart;
	}

	public String getStartTimeStart() {
		return startTimeStart;
	}

	public void setStartTimeEnd(String startTimeEnd) {
		this.startTimeEnd = startTimeEnd;
	}

	public String getStartTimeEnd() {
		return startTimeEnd;
	}

	public void setEndTimeStart(String endTimeStart) {
		this.endTimeStart = endTimeStart;
	}

	public String getEndTimeStart() {
		return endTimeStart;
	}

	public void setEndTimeEnd(String endTimeEnd) {
		this.endTimeEnd = endTimeEnd;
	}

	public String getEndTimeEnd() {
		return endTimeEnd;
	}

	public void setRemarkFuzzy(String remarkFuzzy) {
		this.remarkFuzzy = remarkFuzzy;
	}

	public String getRemarkFuzzy() {
		return remarkFuzzy;
	}

	public void setFinishTimeStart(String finishTimeStart) {
		this.finishTimeStart = finishTimeStart;
	}

	public String getFinishTimeStart() {
		return finishTimeStart;
	}

	public void setFinishTimeEnd(String finishTimeEnd) {
		this.finishTimeEnd = finishTimeEnd;
	}

	public String getFinishTimeEnd() {
		return finishTimeEnd;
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
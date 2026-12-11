package com.smart.campus.entity.query;

import java.util.Date;
import java.math.BigDecimal;

/**
 * @Description: 学生课时学习进度表查询对象
 * @author: FengYue
 * @date: 2026/12/11
 */
public class StudentLessonProgressQuery extends BaseParam {
	/**
	 * 主键
	*/

	private Long id;

	/**
	 * 学生ID（student.user_id）
	*/

	private Long studentId;

	/**
	 * 课程ID（course_info.course_id，冗余便于课程维度聚合）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 课时ID（course_lesson.lesson_id）
	*/

	private String lessonId;

	private String lessonIdFuzzy;

	/**
	 * 课时进度百分比：0.00-100.00
	*/

	private BigDecimal progress;

	/**
	 * 该课时累计学习时长（秒）
	*/

	private Integer learnSeconds;

	/**
	 * 视频总时长（秒），用于进度计算与续播
	*/

	private Integer duration;

	/**
	 * 视频最后播放位置（秒），前端按课时续播
	*/

	private Integer lastPosition;

	/**
	 * 是否学完：1是 0否
	*/

	private Integer completed;

	/**
	 * 首次学习时间
	*/

	private Date startTime;

	private String startTimeStart;

	private String startTimeEnd;

	/**
	 * 最近学习时间
	*/

	private Date lastStudyTime;

	private String lastStudyTimeStart;

	private String lastStudyTimeEnd;

	/**
	 * 学完时间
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


	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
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

	public void setLessonId(String lessonId) {
		this.lessonId = lessonId;
	}

	public String getLessonId() {
		return lessonId;
	}

	public void setProgress(BigDecimal progress) {
		this.progress = progress;
	}

	public BigDecimal getProgress() {
		return progress;
	}

	public void setLearnSeconds(Integer learnSeconds) {
		this.learnSeconds = learnSeconds;
	}

	public Integer getLearnSeconds() {
		return learnSeconds;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setLastPosition(Integer lastPosition) {
		this.lastPosition = lastPosition;
	}

	public Integer getLastPosition() {
		return lastPosition;
	}

	public void setCompleted(Integer completed) {
		this.completed = completed;
	}

	public Integer getCompleted() {
		return completed;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setLastStudyTime(Date lastStudyTime) {
		this.lastStudyTime = lastStudyTime;
	}

	public Date getLastStudyTime() {
		return lastStudyTime;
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

	public void setLessonIdFuzzy(String lessonIdFuzzy) {
		this.lessonIdFuzzy = lessonIdFuzzy;
	}

	public String getLessonIdFuzzy() {
		return lessonIdFuzzy;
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

	public void setLastStudyTimeStart(String lastStudyTimeStart) {
		this.lastStudyTimeStart = lastStudyTimeStart;
	}

	public String getLastStudyTimeStart() {
		return lastStudyTimeStart;
	}

	public void setLastStudyTimeEnd(String lastStudyTimeEnd) {
		this.lastStudyTimeEnd = lastStudyTimeEnd;
	}

	public String getLastStudyTimeEnd() {
		return lastStudyTimeEnd;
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
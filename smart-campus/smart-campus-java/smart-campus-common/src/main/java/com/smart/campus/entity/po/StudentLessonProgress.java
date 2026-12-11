package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 学生课时学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
public class StudentLessonProgress implements Serializable{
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
	/**
	 * 课时ID（course_lesson.lesson_id）
	*/

	private String lessonId;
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

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 最近学习时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastStudyTime;
	/**
	 * 学完时间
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

	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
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

	public void setLessonId(String lesson_id) {
		this.lessonId = lesson_id;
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

	public void setLearnSeconds(Integer learn_seconds) {
		this.learnSeconds = learn_seconds;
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

	public void setLastPosition(Integer last_position) {
		this.lastPosition = last_position;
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

	public void setStartTime(Date start_time) {
		this.startTime = start_time;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setLastStudyTime(Date last_study_time) {
		this.lastStudyTime = last_study_time;
	}

	public Date getLastStudyTime() {
		return lastStudyTime;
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
		return "StudentLessonProgress { "+"主键="+(id == null ? "空" : id)+",学生ID（student.user_id）="+(studentId == null ? "空" : studentId)+",课程ID（course_info.course_id，冗余便于课程维度聚合）="+(courseId == null ? "空" : courseId)+",课时ID（course_lesson.lesson_id）="+(lessonId == null ? "空" : lessonId)+",课时进度百分比：0.00-100.00="+(progress == null ? "空" : progress)+",该课时累计学习时长（秒）="+(learnSeconds == null ? "空" : learnSeconds)+",视频总时长（秒），用于进度计算与续播="+(duration == null ? "空" : duration)+",视频最后播放位置（秒），前端按课时续播="+(lastPosition == null ? "空" : lastPosition)+",是否学完：1是 0否="+(completed == null ? "空" : completed)+",首次学习时间="+(startTime == null ? "空" : DateUtils.format(startTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",最近学习时间="+(lastStudyTime == null ? "空" : DateUtils.format(lastStudyTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",学完时间="+(finishTime == null ? "空" : DateUtils.format(finishTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 学生学习记录日志表
 * @author: FengYue
 * @date: 2026/12/11
 */
public class StudentLearnLog implements Serializable{
	/**
	 * 主键
	*/

	private Long id;
	/**
	 * 学生ID（student.user_id）
	*/

	private Long studentId;
	/**
	 * 课程ID（course_info.course_id）
	*/

	private String courseId;
	/**
	 * 课时ID；非课时学习（如课程级课件）可为空
	*/

	private String lessonId;
	/**
	 * 学习资源ID（resource_info.resource_id），非资源学习可为空
	*/

	private String resourceId;
	/**
	 * 学习类型：1视频 2课件 3课后习题 4其他
	*/

	private Integer learnType;
	/**
	 * 本次学习开始时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 本次学习结束时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
	/**
	 * 本次学习时长（秒）
	*/

	private Integer duration;
	/**
	 * 本次视频起始播放位置（秒）
	*/

	private Integer startPosition;
	/**
	 * 本次视频结束播放位置（秒）
	*/

	private Integer endPosition;
	/**
	 * 学习客户端IP
	*/

	private String ip;
	/**
	 * 落库时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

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

	public void setResourceId(String resource_id) {
		this.resourceId = resource_id;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setLearnType(Integer learn_type) {
		this.learnType = learn_type;
	}

	public Integer getLearnType() {
		return learnType;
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

	public void setStartPosition(Integer start_position) {
		this.startPosition = start_position;
	}

	public Integer getStartPosition() {
		return startPosition;
	}

	public void setEndPosition(Integer end_position) {
		this.endPosition = end_position;
	}

	public Integer getEndPosition() {
		return endPosition;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getIp() {
		return ip;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "StudentLearnLog { "+"主键="+(id == null ? "空" : id)+",学生ID（student.user_id）="+(studentId == null ? "空" : studentId)+",课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",课时ID；非课时学习（如课程级课件）可为空="+(lessonId == null ? "空" : lessonId)+",学习资源ID（resource_info.resource_id），非资源学习可为空="+(resourceId == null ? "空" : resourceId)+",学习类型：1视频 2课件 3课后习题 4其他="+(learnType == null ? "空" : learnType)+",本次学习开始时间="+(startTime == null ? "空" : DateUtils.format(startTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",本次学习结束时间="+(endTime == null ? "空" : DateUtils.format(endTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",本次学习时长（秒）="+(duration == null ? "空" : duration)+",本次视频起始播放位置（秒）="+(startPosition == null ? "空" : startPosition)+",本次视频结束播放位置（秒）="+(endPosition == null ? "空" : endPosition)+",学习客户端IP="+(ip == null ? "空" : ip)+",落库时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
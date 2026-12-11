package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 学生学习记录日志表查询对象
 * @author: FengYue
 * @date: 2026/12/11
 */
public class StudentLearnLogQuery extends BaseParam {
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

	private String courseIdFuzzy;

	/**
	 * 课时ID；非课时学习（如课程级课件）可为空
	*/

	private String lessonId;

	private String lessonIdFuzzy;

	/**
	 * 学习资源ID（resource_info.resource_id），非资源学习可为空
	*/

	private String resourceId;

	private String resourceIdFuzzy;

	/**
	 * 学习类型：1视频 2课件 3课后习题 4其他
	*/

	private Integer learnType;

	/**
	 * 本次学习开始时间
	*/

	private Date startTime;

	private String startTimeStart;

	private String startTimeEnd;

	/**
	 * 本次学习结束时间
	*/

	private Date endTime;

	private String endTimeStart;

	private String endTimeEnd;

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

	private String ipFuzzy;

	/**
	 * 落库时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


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

	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setLearnType(Integer learnType) {
		this.learnType = learnType;
	}

	public Integer getLearnType() {
		return learnType;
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

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setStartPosition(Integer startPosition) {
		this.startPosition = startPosition;
	}

	public Integer getStartPosition() {
		return startPosition;
	}

	public void setEndPosition(Integer endPosition) {
		this.endPosition = endPosition;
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

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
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

	public void setResourceIdFuzzy(String resourceIdFuzzy) {
		this.resourceIdFuzzy = resourceIdFuzzy;
	}

	public String getResourceIdFuzzy() {
		return resourceIdFuzzy;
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

	public void setIpFuzzy(String ipFuzzy) {
		this.ipFuzzy = ipFuzzy;
	}

	public String getIpFuzzy() {
		return ipFuzzy;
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

}
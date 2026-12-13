package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 答题提交表（考试/课后习题通用）查询对象
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmitQuery extends BaseParam {
	/**
	 * 提交ID（UUID）
	*/

	private String submitId;

	private String submitIdFuzzy;

	/**
	 * 提交类型：1考试 2课后习题
	*/

	private Integer submitType;

	/**
	 * 学生ID（student.user_id）
	*/

	private Long studentId;

	/**
	 * 学生班级ID（快照，class_info.class_id）
	*/

	private Long classId;

	/**
	 * 试卷ID（paper_info.paper_id）
	*/

	private String paperId;

	private String paperIdFuzzy;

	/**
	 * 试卷类型快照：1课后习题 2考试试卷
	*/

	private Integer paperType;

	/**
	 * 考试ID（submit_type=1 时有值，exam_info.exam_id）
	*/

	private String examId;

	private String examIdFuzzy;

	/**
	 * 课后习题资源ID（submit_type=2 时有值，course_resource.id）
	*/

	private String courseResourceId;

	private String courseResourceIdFuzzy;

	/**
	 * 课程ID（快照，course_info.course_id）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 课时ID（快照，course_lesson.lesson_id）
	*/

	private String lessonId;

	private String lessonIdFuzzy;

	/**
	 * 提交状态：0作答中(草稿) 1已提交待批阅 2批阅完成
	*/

	private Integer status;

	/**
	 * 提交时间（status>=1 时写入）
	*/

	private Date submitTime;

	private String submitTimeStart;

	private String submitTimeEnd;

	/**
	 * 作答用时（秒）
	*/

	private Integer durationSeconds;

	/**
	 * 提交客户端IP
	*/

	private String submitIp;

	private String submitIpFuzzy;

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


	public void setSubmitId(String submitId) {
		this.submitId = submitId;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setSubmitType(Integer submitType) {
		this.submitType = submitType;
	}

	public Integer getSubmitType() {
		return submitType;
	}

	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setClassId(Long classId) {
		this.classId = classId;
	}

	public Long getClassId() {
		return classId;
	}

	public void setPaperId(String paperId) {
		this.paperId = paperId;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setPaperType(Integer paperType) {
		this.paperType = paperType;
	}

	public Integer getPaperType() {
		return paperType;
	}

	public void setExamId(String examId) {
		this.examId = examId;
	}

	public String getExamId() {
		return examId;
	}

	public void setCourseResourceId(String courseResourceId) {
		this.courseResourceId = courseResourceId;
	}

	public String getCourseResourceId() {
		return courseResourceId;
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

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
	}

	public void setSubmitTime(Date submitTime) {
		this.submitTime = submitTime;
	}

	public Date getSubmitTime() {
		return submitTime;
	}

	public void setDurationSeconds(Integer durationSeconds) {
		this.durationSeconds = durationSeconds;
	}

	public Integer getDurationSeconds() {
		return durationSeconds;
	}

	public void setSubmitIp(String submitIp) {
		this.submitIp = submitIp;
	}

	public String getSubmitIp() {
		return submitIp;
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

	public void setSubmitIdFuzzy(String submitIdFuzzy) {
		this.submitIdFuzzy = submitIdFuzzy;
	}

	public String getSubmitIdFuzzy() {
		return submitIdFuzzy;
	}

	public void setPaperIdFuzzy(String paperIdFuzzy) {
		this.paperIdFuzzy = paperIdFuzzy;
	}

	public String getPaperIdFuzzy() {
		return paperIdFuzzy;
	}

	public void setExamIdFuzzy(String examIdFuzzy) {
		this.examIdFuzzy = examIdFuzzy;
	}

	public String getExamIdFuzzy() {
		return examIdFuzzy;
	}

	public void setCourseResourceIdFuzzy(String courseResourceIdFuzzy) {
		this.courseResourceIdFuzzy = courseResourceIdFuzzy;
	}

	public String getCourseResourceIdFuzzy() {
		return courseResourceIdFuzzy;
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

	public void setSubmitTimeStart(String submitTimeStart) {
		this.submitTimeStart = submitTimeStart;
	}

	public String getSubmitTimeStart() {
		return submitTimeStart;
	}

	public void setSubmitTimeEnd(String submitTimeEnd) {
		this.submitTimeEnd = submitTimeEnd;
	}

	public String getSubmitTimeEnd() {
		return submitTimeEnd;
	}

	public void setSubmitIpFuzzy(String submitIpFuzzy) {
		this.submitIpFuzzy = submitIpFuzzy;
	}

	public String getSubmitIpFuzzy() {
		return submitIpFuzzy;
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
package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 答题提交表（考试/课后习题通用）
 * @author: FengYue
 * @date: 2026/12/14
 */
public class PaperSubmit implements Serializable{
	/**
	 * 提交ID（UUID）
	*/

	private String submitId;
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
	/**
	 * 试卷类型快照：1课后习题 2考试试卷
	*/

	private Integer paperType;
	/**
	 * 考试ID（submit_type=1 时有值，exam_info.exam_id）
	*/

	private String examId;
	/**
	 * 课后习题资源ID（submit_type=2 时有值，course_resource.id）
	*/

	private String courseResourceId;
	/**
	 * 课程ID（快照，course_info.course_id）
	*/

	private String courseId;
	/**
	 * 课时ID（快照，course_lesson.lesson_id）
	*/

	private String lessonId;
	/**
	 * 提交状态：0作答中(草稿) 1已提交待批阅 2批阅完成
	*/

	@JsonIgnore
	private Integer status;
	/**
	 * 提交时间（status>=1 时写入）
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date submitTime;
	/**
	 * 作答用时（秒）
	*/

	private Integer durationSeconds;
	/**
	 * 提交客户端IP
	*/

	private String submitIp;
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

	public void setSubmitId(String submit_id) {
		this.submitId = submit_id;
	}

	public String getSubmitId() {
		return submitId;
	}

	public void setSubmitType(Integer submit_type) {
		this.submitType = submit_type;
	}

	public Integer getSubmitType() {
		return submitType;
	}

	public void setStudentId(Long student_id) {
		this.studentId = student_id;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setClassId(Long class_id) {
		this.classId = class_id;
	}

	public Long getClassId() {
		return classId;
	}

	public void setPaperId(String paper_id) {
		this.paperId = paper_id;
	}

	public String getPaperId() {
		return paperId;
	}

	public void setPaperType(Integer paper_type) {
		this.paperType = paper_type;
	}

	public Integer getPaperType() {
		return paperType;
	}

	public void setExamId(String exam_id) {
		this.examId = exam_id;
	}

	public String getExamId() {
		return examId;
	}

	public void setCourseResourceId(String course_resource_id) {
		this.courseResourceId = course_resource_id;
	}

	public String getCourseResourceId() {
		return courseResourceId;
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

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
	}

	public void setSubmitTime(Date submit_time) {
		this.submitTime = submit_time;
	}

	public Date getSubmitTime() {
		return submitTime;
	}

	public void setDurationSeconds(Integer duration_seconds) {
		this.durationSeconds = duration_seconds;
	}

	public Integer getDurationSeconds() {
		return durationSeconds;
	}

	public void setSubmitIp(String submit_ip) {
		this.submitIp = submit_ip;
	}

	public String getSubmitIp() {
		return submitIp;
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
		return "PaperSubmit { "+"提交ID（UUID）="+(submitId == null ? "空" : submitId)+",提交类型：1考试 2课后习题="+(submitType == null ? "空" : submitType)+",学生ID（student.user_id）="+(studentId == null ? "空" : studentId)+",学生班级ID（快照，class_info.class_id）="+(classId == null ? "空" : classId)+",试卷ID（paper_info.paper_id）="+(paperId == null ? "空" : paperId)+",试卷类型快照：1课后习题 2考试试卷="+(paperType == null ? "空" : paperType)+",考试ID（submit_type=1 时有值，exam_info.exam_id）="+(examId == null ? "空" : examId)+",课后习题资源ID（submit_type=2 时有值，course_resource.id）="+(courseResourceId == null ? "空" : courseResourceId)+",课程ID（快照，course_info.course_id）="+(courseId == null ? "空" : courseId)+",课时ID（快照，course_lesson.lesson_id）="+(lessonId == null ? "空" : lessonId)+",提交状态：0作答中(草稿) 1已提交待批阅 2批阅完成="+(status == null ? "空" : status)+",提交时间（status>=1 时写入）="+(submitTime == null ? "空" : DateUtils.format(submitTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",作答用时（秒）="+(durationSeconds == null ? "空" : durationSeconds)+",提交客户端IP="+(submitIp == null ? "空" : submitIp)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
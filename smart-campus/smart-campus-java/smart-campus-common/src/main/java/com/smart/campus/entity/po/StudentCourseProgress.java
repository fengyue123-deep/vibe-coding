package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 学生课程学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
public class StudentCourseProgress implements Serializable{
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
	 * 课程进度百分比：0.00-100.00
	*/

	private BigDecimal progress;
	/**
	 * 累计学习时长（秒）
	*/

	private Integer learnSeconds;
	/**
	 * 最近学习课时ID，用于“继续学习”入口
	*/

	private String lastLessonId;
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
	 * 学完时间（进度达到100时写入）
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

	public void setLastLessonId(String last_lesson_id) {
		this.lastLessonId = last_lesson_id;
	}

	public String getLastLessonId() {
		return lastLessonId;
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
		return "StudentCourseProgress { "+"主键="+(id == null ? "空" : id)+",学生ID（student.user_id）="+(studentId == null ? "空" : studentId)+",课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",课程进度百分比：0.00-100.00="+(progress == null ? "空" : progress)+",累计学习时长（秒）="+(learnSeconds == null ? "空" : learnSeconds)+",最近学习课时ID，用于“继续学习”入口="+(lastLessonId == null ? "空" : lastLessonId)+",首次学习时间="+(startTime == null ? "空" : DateUtils.format(startTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",最近学习时间="+(lastStudyTime == null ? "空" : DateUtils.format(lastStudyTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",学完时间（进度达到100时写入）="+(finishTime == null ? "空" : DateUtils.format(finishTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
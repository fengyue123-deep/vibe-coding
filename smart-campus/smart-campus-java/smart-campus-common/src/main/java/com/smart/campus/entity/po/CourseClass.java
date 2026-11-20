package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 课程-班级关联表（课程所属班级）
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseClass implements Serializable{
	/**
	 * 主键
	*/

	private Long id;
	/**
	 * 课程ID（course_info.course_id）
	*/

	private String courseId;
	/**
	 * 班级ID（class_info.class_id）
	*/

	private Long classId;
	/**
	 * 创建时间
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

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setClassId(Long class_id) {
		this.classId = class_id;
	}

	public Long getClassId() {
		return classId;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "CourseClass { "+"主键="+(id == null ? "空" : id)+",课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",班级ID（class_info.class_id）="+(classId == null ? "空" : classId)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 教师-班级关联表
 * @author: FengYue
 * @date: 2026/08/22
 */
public class TeacherClass implements Serializable{
	/**
	 * 主键
	*/

	private Long id;
	/**
	 * 教师ID（sys_user.user_id，role_type=2）
	*/

	private Long teacherId;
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

	public void setTeacherId(Long teacher_id) {
		this.teacherId = teacher_id;
	}

	public Long getTeacherId() {
		return teacherId;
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
		return "TeacherClass { "+"主键="+(id == null ? "空" : id)+",教师ID（sys_user.user_id，role_type=2）="+(teacherId == null ? "空" : teacherId)+",班级ID（class_info.class_id）="+(classId == null ? "空" : classId)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
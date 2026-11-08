package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 教师-班级关联表查询对象
 * @author: FengYue
 * @date: 2026/08/22
 */
public class TeacherClassQuery extends BaseParam {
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

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setTeacherId(Long teacherId) {
		this.teacherId = teacherId;
	}

	public Long getTeacherId() {
		return teacherId;
	}

	public void setClassId(Long classId) {
		this.classId = classId;
	}

	public Long getClassId() {
		return classId;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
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

	/**
	 * 教师ID集合（列表批量取带班班级名用）
	 */
	private java.util.List<Long> teacherIds;

	public java.util.List<Long> getTeacherIds() {
		return teacherIds;
	}

	public void setTeacherIds(java.util.List<Long> teacherIds) {
		this.teacherIds = teacherIds;
	}

}
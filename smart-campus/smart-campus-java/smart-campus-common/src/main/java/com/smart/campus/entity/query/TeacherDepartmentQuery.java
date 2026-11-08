package com.smart.campus.entity.query;

import java.util.Date;
import java.util.List;

/**
 * @Description: 教师-院系关联表查询对象
 * @author: FengYue
 * @date: 2026/11/07
 */
public class TeacherDepartmentQuery extends BaseParam {
	/**
	 * 主键
	*/

	private Long id;

	/**
	 * 教师ID（sys_user.user_id，role_type=2）
	*/

	private Long teacherId;

	/**
	 * 院系ID（department.department_id）
	*/

	private Long departmentId;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;

	/**
	 * 教师ID集合（列表批量取院系名用）
	 */
	private List<Long> teacherIds;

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

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public Long getDepartmentId() {
		return departmentId;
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

	public List<Long> getTeacherIds() {
		return teacherIds;
	}

	public void setTeacherIds(List<Long> teacherIds) {
		this.teacherIds = teacherIds;
	}
}

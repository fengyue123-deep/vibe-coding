package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 课程资源关联表（视频/课件/课后习题）查询对象
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseResourceQuery extends BaseParam {
	/**
	 * 主键(UUID)
	*/

	private String id;

	private String idFuzzy;

	/**
	 * 课程ID（course_info.course_id）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 所属课时ID；NULL表示课程级资源
	*/

	private String lessonId;

	private String lessonIdFuzzy;

	/**
	 * 资源类型：1视频 2课件 3课后习题
	*/

	private Integer resourceType;

	/**
	 * 是否是主资源1:是 0:不是
	*/

	private Integer isPrimary;

	/**
	 * 资源ID：视频/课件=resource_info.resource_id，课后习题=paper_info.paper_id
	*/

	private String resourceId;

	private String resourceIdFuzzy;

	/**
	 * 资源排序
	*/

	private Integer sortOrder;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;


	public void setId(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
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

	public void setResourceType(Integer resourceType) {
		this.resourceType = resourceType;
	}

	public Integer getResourceType() {
		return resourceType;
	}

	public void setIsPrimary(Integer isPrimary) {
		this.isPrimary = isPrimary;
	}

	public Integer getIsPrimary() {
		return isPrimary;
	}

	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setIdFuzzy(String idFuzzy) {
		this.idFuzzy = idFuzzy;
	}

	public String getIdFuzzy() {
		return idFuzzy;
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
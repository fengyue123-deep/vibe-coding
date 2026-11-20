package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 课程资源关联表（视频/课件/课后习题）
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseResource implements Serializable{
	/**
	 * 主键(UUID)
	*/

	private String id;
	/**
	 * 课程ID（course_info.course_id）
	*/

	private String courseId;
	/**
	 * 所属课时ID；NULL表示课程级资源
	*/

	private String lessonId;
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
	/**
	 * 资源排序
	*/

	private Integer sortOrder;
	/**
	 * 创建时间
	*/

	@JsonFormat (pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat (pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	public void setId(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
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

	public void setResourceType(Integer resource_type) {
		this.resourceType = resource_type;
	}

	public Integer getResourceType() {
		return resourceType;
	}

	public void setIsPrimary(Integer is_primary) {
		this.isPrimary = is_primary;
	}

	public Integer getIsPrimary() {
		return isPrimary;
	}

	public void setResourceId(String resource_id) {
		this.resourceId = resource_id;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setSortOrder(Integer sort_order) {
		this.sortOrder = sort_order;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setCreateTime(Date create_time) {
		this.createTime = create_time;
	}

	public Date getCreateTime() {
		return createTime;
	}
	@Override
	public String toString() {
		return "CourseResource { "+"主键(UUID)="+(id == null ? "空" : id)+",课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",所属课时ID；NULL表示课程级资源="+(lessonId == null ? "空" : lessonId)+",资源类型：1视频 2课件 3课后习题="+(resourceType == null ? "空" : resourceType)+",是否是主资源1:是 0:不是="+(isPrimary == null ? "空" : isPrimary)+",资源ID：视频/课件=resource_info.resource_id，课后习题=paper_info.paper_id="+(resourceId == null ? "空" : resourceId)+",资源排序="+(sortOrder == null ? "空" : sortOrder)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
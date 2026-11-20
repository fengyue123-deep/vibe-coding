package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 课程课时表
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseLesson implements Serializable{
	/**
	 * 课时ID(UUID)
	*/

	private String lessonId;
	/**
	 * 所属课程ID（冗余字段，便于按课程直接筛选）
	*/

	private String courseId;
	/**
	 * 所属章节ID（course_chapter.chapter_id）
	*/

	private String chapterId;
	/**
	 * 课时名称
	*/

	private String lessonName;
	/**
	 * 课时说明
	*/

	private String description;
	/**
	 * 课时排序
	*/

	private Integer sortOrder;
	/**
	 * 状态：1启用 0停用
	*/

	@JsonIgnore
	private Integer status;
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

	public void setLessonId(String lesson_id) {
		this.lessonId = lesson_id;
	}

	public String getLessonId() {
		return lessonId;
	}

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterId(String chapter_id) {
		this.chapterId = chapter_id;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setLessonName(String lesson_name) {
		this.lessonName = lesson_name;
	}

	public String getLessonName() {
		return lessonName;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public void setSortOrder(Integer sort_order) {
		this.sortOrder = sort_order;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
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
		return "CourseLesson { "+"课时ID(UUID)="+(lessonId == null ? "空" : lessonId)+",所属课程ID（冗余字段，便于按课程直接筛选）="+(courseId == null ? "空" : courseId)+",所属章节ID（course_chapter.chapter_id）="+(chapterId == null ? "空" : chapterId)+",课时名称="+(lessonName == null ? "空" : lessonName)+",课时说明="+(description == null ? "空" : description)+",课时排序="+(sortOrder == null ? "空" : sortOrder)+",状态：1启用 0停用="+(status == null ? "空" : status)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
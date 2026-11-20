package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 课程章节表
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseChapter implements Serializable{
	/**
	 * 章节ID(UUID)
	*/

	private String chapterId;
	/**
	 * 所属课程ID（course_info.course_id）
	*/

	private String courseId;
	/**
	 * 章节名称
	*/

	private String chapterName;
	/**
	 * 章节说明
	*/

	private String description;
	/**
	 * 章节排序
	*/

	private Integer sortOrder;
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

	public void setChapterId(String chapter_id) {
		this.chapterId = chapter_id;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setCourseId(String course_id) {
		this.courseId = course_id;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterName(String chapter_name) {
		this.chapterName = chapter_name;
	}

	public String getChapterName() {
		return chapterName;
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
		return "CourseChapter { "+"章节ID(UUID)="+(chapterId == null ? "空" : chapterId)+",所属课程ID（course_info.course_id）="+(courseId == null ? "空" : courseId)+",章节名称="+(chapterName == null ? "空" : chapterName)+",章节说明="+(description == null ? "空" : description)+",章节排序="+(sortOrder == null ? "空" : sortOrder)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+" } ";
	}
}
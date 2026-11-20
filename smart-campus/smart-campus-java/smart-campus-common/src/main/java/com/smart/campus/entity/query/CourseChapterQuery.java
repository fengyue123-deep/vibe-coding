package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 课程章节表查询对象
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseChapterQuery extends BaseParam {
	/**
	 * 章节ID(UUID)
	*/

	private String chapterId;

	private String chapterIdFuzzy;

	/**
	 * 所属课程ID（course_info.course_id）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 章节名称
	*/

	private String chapterName;

	private String chapterNameFuzzy;

	/**
	 * 章节说明
	*/

	private String description;

	private String descriptionFuzzy;

	/**
	 * 章节排序
	*/

	private Integer sortOrder;

	/**
	 * 创建时间
	*/

	private Date createTime;

	private String createTimeStart;

	private String createTimeEnd;

	/**
	 * 更新时间
	*/

	private Date updateTime;

	private String updateTimeStart;

	private String updateTimeEnd;


	public void setChapterId(String chapterId) {
		this.chapterId = chapterId;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterName(String chapterName) {
		this.chapterName = chapterName;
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

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setChapterIdFuzzy(String chapterIdFuzzy) {
		this.chapterIdFuzzy = chapterIdFuzzy;
	}

	public String getChapterIdFuzzy() {
		return chapterIdFuzzy;
	}

	public void setCourseIdFuzzy(String courseIdFuzzy) {
		this.courseIdFuzzy = courseIdFuzzy;
	}

	public String getCourseIdFuzzy() {
		return courseIdFuzzy;
	}

	public void setChapterNameFuzzy(String chapterNameFuzzy) {
		this.chapterNameFuzzy = chapterNameFuzzy;
	}

	public String getChapterNameFuzzy() {
		return chapterNameFuzzy;
	}

	public void setDescriptionFuzzy(String descriptionFuzzy) {
		this.descriptionFuzzy = descriptionFuzzy;
	}

	public String getDescriptionFuzzy() {
		return descriptionFuzzy;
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

	public void setUpdateTimeStart(String updateTimeStart) {
		this.updateTimeStart = updateTimeStart;
	}

	public String getUpdateTimeStart() {
		return updateTimeStart;
	}

	public void setUpdateTimeEnd(String updateTimeEnd) {
		this.updateTimeEnd = updateTimeEnd;
	}

	public String getUpdateTimeEnd() {
		return updateTimeEnd;
	}

}
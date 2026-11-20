package com.smart.campus.entity.query;

import java.util.Date;

/**
 * @Description: 课程课时表查询对象
 * @author: FengYue
 * @date: 2026/11/19
 */
public class CourseLessonQuery extends BaseParam {
	/**
	 * 课时ID(UUID)
	*/

	private String lessonId;

	private String lessonIdFuzzy;

	/**
	 * 所属课程ID（冗余字段，便于按课程直接筛选）
	*/

	private String courseId;

	private String courseIdFuzzy;

	/**
	 * 所属章节ID（course_chapter.chapter_id）
	*/

	private String chapterId;

	private String chapterIdFuzzy;

	/**
	 * 课时名称
	*/

	private String lessonName;

	private String lessonNameFuzzy;

	/**
	 * 课时说明
	*/

	private String description;

	private String descriptionFuzzy;

	/**
	 * 课时排序
	*/

	private Integer sortOrder;

	/**
	 * 状态：1启用 0停用
	*/

	private Integer status;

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


	public void setLessonId(String lessonId) {
		this.lessonId = lessonId;
	}

	public String getLessonId() {
		return lessonId;
	}

	public void setCourseId(String courseId) {
		this.courseId = courseId;
	}

	public String getCourseId() {
		return courseId;
	}

	public void setChapterId(String chapterId) {
		this.chapterId = chapterId;
	}

	public String getChapterId() {
		return chapterId;
	}

	public void setLessonName(String lessonName) {
		this.lessonName = lessonName;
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

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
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

	public void setLessonIdFuzzy(String lessonIdFuzzy) {
		this.lessonIdFuzzy = lessonIdFuzzy;
	}

	public String getLessonIdFuzzy() {
		return lessonIdFuzzy;
	}

	public void setCourseIdFuzzy(String courseIdFuzzy) {
		this.courseIdFuzzy = courseIdFuzzy;
	}

	public String getCourseIdFuzzy() {
		return courseIdFuzzy;
	}

	public void setChapterIdFuzzy(String chapterIdFuzzy) {
		this.chapterIdFuzzy = chapterIdFuzzy;
	}

	public String getChapterIdFuzzy() {
		return chapterIdFuzzy;
	}

	public void setLessonNameFuzzy(String lessonNameFuzzy) {
		this.lessonNameFuzzy = lessonNameFuzzy;
	}

	public String getLessonNameFuzzy() {
		return lessonNameFuzzy;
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
package com.smart.campus.entity.query;

import java.util.Date;
import java.util.List;

/**
 * @Description: 资源信息表（目录+文件统一存储）查询对象
 * @author: FengYue
 * @date: 2026/11/10
 */
public class ResourceInfoQuery extends BaseParam {
	/**
	 * 资源ID(UUID)
	*/

	private String resourceId;

	private String resourceIdFuzzy;

	/**
	 * 父节点ID，0表示根节点
	*/

	private String parentId;

	private String parentIdFuzzy;

	/**
	 * 父节点ID集合（用于按目录子树批量过滤文件）
	*/

	private List<String> parentIdList;

	/**
	 * 节点类型:1目录 2文件
	*/

	private Integer nodeType;

	/**
	 * 资源名称
	*/

	private String resourceName;

	private String resourceNameFuzzy;

	/**
	 * 资源类型:1 视频 2图片 3文档 4压缩包 5其他（仅文件使用）
	*/

	private Integer resourceType;

	/**
	 * 资源存储路径/URL（仅文件使用）
	*/

	private String resourcePath;

	private String resourcePathFuzzy;

	/**
	 * 原始文件名（仅文件使用）
	*/

	private String originalName;

	private String originalNameFuzzy;

	/**
	 * 文件大小（字节，仅文件使用）
	*/

	private Long fileSize;

	/**
	 * 文件扩展名（仅文件使用）
	*/

	private String fileExt;

	private String fileExtFuzzy;

	/**
	 * 封面图url，（仅视频使用）
	*/

	private String coverPath;

	private String coverPathFuzzy;

	/**
	 * 资源描述
	*/

	private String description;

	private String descriptionFuzzy;

	/**
	 * 上传用户ID
	*/

	private Integer uploadUserId;

	/**
	 * 状态:1上传中 2转码中 3上传成功  4转码失败 5上传失败 （仅文件使用）
	*/

	private Integer status;

	/**
	 * 排序权重（仅目录使用）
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

	/**
	 * 视频时长（秒，仅视频使用）
	*/

	private Integer duration;

	/**
	 * MIME类型（仅文件使用）
	*/

	private String mimeType;

	private String mimeTypeFuzzy;


	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setParentId(String parentId) {
		this.parentId = parentId;
	}

	public String getParentId() {
		return parentId;
	}

	public void setNodeType(Integer nodeType) {
		this.nodeType = nodeType;
	}

	public Integer getNodeType() {
		return nodeType;
	}

	public void setResourceName(String resourceName) {
		this.resourceName = resourceName;
	}

	public String getResourceName() {
		return resourceName;
	}

	public void setResourceType(Integer resourceType) {
		this.resourceType = resourceType;
	}

	public Integer getResourceType() {
		return resourceType;
	}

	public void setResourcePath(String resourcePath) {
		this.resourcePath = resourcePath;
	}

	public String getResourcePath() {
		return resourcePath;
	}

	public void setOriginalName(String originalName) {
		this.originalName = originalName;
	}

	public String getOriginalName() {
		return originalName;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileExt(String fileExt) {
		this.fileExt = fileExt;
	}

	public String getFileExt() {
		return fileExt;
	}

	public void setCoverPath(String coverPath) {
		this.coverPath = coverPath;
	}

	public String getCoverPath() {
		return coverPath;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public void setUploadUserId(Integer uploadUserId) {
		this.uploadUserId = uploadUserId;
	}

	public Integer getUploadUserId() {
		return uploadUserId;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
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

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}

	public String getMimeType() {
		return mimeType;
	}

	public void setResourceIdFuzzy(String resourceIdFuzzy) {
		this.resourceIdFuzzy = resourceIdFuzzy;
	}

	public String getResourceIdFuzzy() {
		return resourceIdFuzzy;
	}

	public void setParentIdFuzzy(String parentIdFuzzy) {
		this.parentIdFuzzy = parentIdFuzzy;
	}

	public String getParentIdFuzzy() {
		return parentIdFuzzy;
	}

	public void setParentIdList(List<String> parentIdList) {
		this.parentIdList = parentIdList;
	}

	public List<String> getParentIdList() {
		return parentIdList;
	}

	public void setResourceNameFuzzy(String resourceNameFuzzy) {
		this.resourceNameFuzzy = resourceNameFuzzy;
	}

	public String getResourceNameFuzzy() {
		return resourceNameFuzzy;
	}

	public void setResourcePathFuzzy(String resourcePathFuzzy) {
		this.resourcePathFuzzy = resourcePathFuzzy;
	}

	public String getResourcePathFuzzy() {
		return resourcePathFuzzy;
	}

	public void setOriginalNameFuzzy(String originalNameFuzzy) {
		this.originalNameFuzzy = originalNameFuzzy;
	}

	public String getOriginalNameFuzzy() {
		return originalNameFuzzy;
	}

	public void setFileExtFuzzy(String fileExtFuzzy) {
		this.fileExtFuzzy = fileExtFuzzy;
	}

	public String getFileExtFuzzy() {
		return fileExtFuzzy;
	}

	public void setCoverPathFuzzy(String coverPathFuzzy) {
		this.coverPathFuzzy = coverPathFuzzy;
	}

	public String getCoverPathFuzzy() {
		return coverPathFuzzy;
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

	public void setMimeTypeFuzzy(String mimeTypeFuzzy) {
		this.mimeTypeFuzzy = mimeTypeFuzzy;
	}

	public String getMimeTypeFuzzy() {
		return mimeTypeFuzzy;
	}

}
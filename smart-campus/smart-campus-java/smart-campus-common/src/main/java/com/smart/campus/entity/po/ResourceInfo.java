package com.smart.campus.entity.po;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.smart.campus.enums.DateTimePatternEnum;
import com.smart.campus.utils.DateUtils;
import java.util.Date;
import java.io.Serializable;

/**
 * @Description: 资源信息表（目录+文件统一存储）
 * @author: FengYue
 * @date: 2026/11/10
 */
public class ResourceInfo implements Serializable{
	/**
	 * 资源ID(UUID)
	*/

	private String resourceId;
	/**
	 * 父节点ID，0表示根节点
	*/

	private String parentId;
	/**
	 * 节点类型:1目录 2文件
	*/

	private Integer nodeType;
	/**
	 * 资源名称
	*/

	private String resourceName;
	/**
	 * 资源类型:1 视频 2图片 3文档 4压缩包 5其他（仅文件使用）
	*/

	private Integer resourceType;
	/**
	 * 资源存储路径/URL（仅文件使用）
	*/

	private String resourcePath;
	/**
	 * 原始文件名（仅文件使用）
	*/

	private String originalName;
	/**
	 * 文件大小（字节，仅文件使用）
	*/

	private Long fileSize;
	/**
	 * 文件扩展名（仅文件使用）
	*/

	private String fileExt;
	/**
	 * 封面图url，（仅视频使用）
	*/

	private String coverPath;
	/**
	 * 资源描述
	*/

	private String description;
	/**
	 * 上传用户ID
	*/

	private Integer uploadUserId;
	/**
	 * 状态:1上传中 2转码中 3上传成功  4转码失败 5上传失败 （仅文件使用）
	*/

	@JsonIgnore
	private Integer status;
	/**
	 * 排序权重（仅目录使用）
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
	/**
	 * 视频时长（秒，仅视频使用）
	*/

	private Integer duration;
	/**
	 * MIME类型（仅文件使用）
	*/

	private String mimeType;

	public void setResourceId(String resource_id) {
		this.resourceId = resource_id;
	}

	public String getResourceId() {
		return resourceId;
	}

	public void setParentId(String parent_id) {
		this.parentId = parent_id;
	}

	public String getParentId() {
		return parentId;
	}

	public void setNodeType(Integer node_type) {
		this.nodeType = node_type;
	}

	public Integer getNodeType() {
		return nodeType;
	}

	public void setResourceName(String resource_name) {
		this.resourceName = resource_name;
	}

	public String getResourceName() {
		return resourceName;
	}

	public void setResourceType(Integer resource_type) {
		this.resourceType = resource_type;
	}

	public Integer getResourceType() {
		return resourceType;
	}

	public void setResourcePath(String resource_path) {
		this.resourcePath = resource_path;
	}

	public String getResourcePath() {
		return resourcePath;
	}

	public void setOriginalName(String original_name) {
		this.originalName = original_name;
	}

	public String getOriginalName() {
		return originalName;
	}

	public void setFileSize(Long file_size) {
		this.fileSize = file_size;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileExt(String file_ext) {
		this.fileExt = file_ext;
	}

	public String getFileExt() {
		return fileExt;
	}

	public void setCoverPath(String cover_path) {
		this.coverPath = cover_path;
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

	public void setUploadUserId(Integer upload_user_id) {
		this.uploadUserId = upload_user_id;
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

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setMimeType(String mime_type) {
		this.mimeType = mime_type;
	}

	public String getMimeType() {
		return mimeType;
	}
	@Override
	public String toString() {
		return "ResourceInfo { "+"资源ID(UUID)="+(resourceId == null ? "空" : resourceId)+",父节点ID，0表示根节点="+(parentId == null ? "空" : parentId)+",节点类型:1目录 2文件="+(nodeType == null ? "空" : nodeType)+",资源名称="+(resourceName == null ? "空" : resourceName)+",资源类型:1 视频 2图片 3文档 4压缩包 5其他（仅文件使用）="+(resourceType == null ? "空" : resourceType)+",资源存储路径/URL（仅文件使用）="+(resourcePath == null ? "空" : resourcePath)+",原始文件名（仅文件使用）="+(originalName == null ? "空" : originalName)+",文件大小（字节，仅文件使用）="+(fileSize == null ? "空" : fileSize)+",文件扩展名（仅文件使用）="+(fileExt == null ? "空" : fileExt)+",封面图url，（仅视频使用）="+(coverPath == null ? "空" : coverPath)+",资源描述="+(description == null ? "空" : description)+",上传用户ID="+(uploadUserId == null ? "空" : uploadUserId)+",状态:1上传中 2转码中 3上传成功  4转码失败 5上传失败 （仅文件使用）="+(status == null ? "空" : status)+",排序权重（仅目录使用）="+(sortOrder == null ? "空" : sortOrder)+",创建时间="+(createTime == null ? "空" : DateUtils.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",更新时间="+(updateTime == null ? "空" : DateUtils.format(updateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+",视频时长（秒，仅视频使用）="+(duration == null ? "空" : duration)+",MIME类型（仅文件使用）="+(mimeType == null ? "空" : mimeType)+" } ";
	}
}
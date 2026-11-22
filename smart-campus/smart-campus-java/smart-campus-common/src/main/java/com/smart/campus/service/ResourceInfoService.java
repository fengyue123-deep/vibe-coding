package com.smart.campus.service;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import java.util.List;
import java.util.Map;

/**
 * @Description: 资源信息表（目录+文件统一存储）
 * @author: FengYue
 * @date: 2026/11/10
 */
public interface ResourceInfoService {
	/**
	 * 根据条件查询列表
	*/
	List<ResourceInfo> findListByParam(ResourceInfoQuery query);

	/**
	 * 根据条件查询数量
	*/
	Integer findCountByParam(ResourceInfoQuery query);

	/**
	 * 分页查询
	*/
	PaginationResultVo<ResourceInfo> findListByPage(ResourceInfoQuery query);

	/**
	 * 新增
	*/
	Integer add(ResourceInfo bean);

	/**
	 * 批量新增
	*/
	Integer addBatch(List<ResourceInfo> listBean);

	/**
	 * 批量新增或修改
	*/
	Integer addOrUpdateBatch(List<ResourceInfo> listBean);

	/**
	 * 根据ResourceId查询
	*/
	ResourceInfo getByResourceId(String resourceId);

	/**
	 * 根据ResourceId更新
	*/
	Integer updateByResourceId(ResourceInfo bean,String resourceId);

	/**
	 * 根据ResourceId删除
	*/
	Integer deleteByResourceId(String resourceId);

	/**
	 * 按父节点集合批量更新父节点（限定节点类型）
	*/
	Integer updateParentIdByParentIds(String newParentId, List<String> parentIds, Integer nodeType);

	/**
	 * 按资源ID集合批量更新父节点（限定节点类型）
	*/
	Integer updateParentIdByResourceIds(String newParentId, List<String> resourceIds, Integer nodeType);

	/**
	 * 按资源ID集合批量删除
	*/
	Integer deleteByResourceIds(List<String> resourceIds);

	/**
	 * 统计每个父节点下的文件数量
	*/
	List<Map<String, Object>> findFileCountGroupByParent();

	/**
	 * 批量更新目录排序
	*/
	Integer updateSortBatch(List<ResourceInfo> listBean);

	/**
	 * 按资源ID集合批量查询
	*/
	List<ResourceInfo> findListByResourceIds(List<String> resourceIds);

	/**
	 * 查询上传过文件的用户ID（去重）
	*/
	List<Integer> findUploaderIds();

}
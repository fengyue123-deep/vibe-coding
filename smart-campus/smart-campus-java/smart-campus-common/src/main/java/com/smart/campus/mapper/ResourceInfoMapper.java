package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description: 资源信息表（目录+文件统一存储）mapper
 * @author: FengYue
 * @date: 2026/11/10
 */
public interface ResourceInfoMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据ResourceId查询
	*/
	T selectByResourceId(@Param("resourceId")String resourceId);

	/**
	 * 根据ResourceId更新
	*/
	Integer updateByResourceId(@Param("bean")T t,@Param("resourceId")String resourceId);

	/**
	 * 根据ResourceId删除
	*/
	Integer deleteByResourceId(@Param("resourceId")String resourceId);

	/**
	 * 按父节点集合批量更新父节点（可限定节点类型）
	*/
	Integer updateParentIdByParentIds(@Param("newParentId")String newParentId,
									  @Param("parentIds")List<String> parentIds,
									  @Param("nodeType")Integer nodeType);

	/**
	 * 按资源ID集合批量更新父节点（可限定节点类型）
	*/
	Integer updateParentIdByResourceIds(@Param("newParentId")String newParentId,
										@Param("resourceIds")List<String> resourceIds,
										@Param("nodeType")Integer nodeType);

	/**
	 * 按资源ID集合批量删除
	*/
	Integer deleteByResourceIds(@Param("resourceIds")List<String> resourceIds);

	/**
	 * 统计每个父节点下的文件数量（仅 node_type = 2）
	 * 返回列：parentId、total
	*/
	List<Map<String, Object>> selectFileCountGroupByParent();

	/**
	 * 批量更新目录排序（按传入顺序从 1 递增重写 sort_order）
	*/
	Integer updateSortBatch(@Param("list")List<T> list);

	/**
	 * 按资源ID集合批量查询
	*/
	List<T> selectByResourceIds(@Param("resourceIds")List<String> resourceIds);

	/**
	 * 查询上传过文件的用户ID（去重，仅文件节点）
	*/
	List<Integer> selectUploaderIds();

}
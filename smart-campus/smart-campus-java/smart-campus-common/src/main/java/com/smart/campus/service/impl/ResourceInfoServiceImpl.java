package com.smart.campus.service.impl;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.ResourceInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.ResourceInfoMapper;
import java.util.List;
import java.util.Map;

/**
 * @Description: 资源信息表（目录+文件统一存储）
 * @author: FengYue
 * @date: 2026/11/10
 */
@Service("resourceInfoService")
public class ResourceInfoServiceImpl implements ResourceInfoService {

	@Resource
	private ResourceInfoMapper<ResourceInfo,ResourceInfoQuery> resourceInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<ResourceInfo> findListByParam(ResourceInfoQuery query){
		return this.resourceInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(ResourceInfoQuery query){
		return this.resourceInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<ResourceInfo> findListByPage(ResourceInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<ResourceInfo> list = this.findListByParam(query);
		PaginationResultVo<ResourceInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(ResourceInfo bean){
		return this.resourceInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<ResourceInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<ResourceInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据ResourceId查询
	*/
	public ResourceInfo getByResourceId(String resourceId){
		return this.resourceInfoMapper.selectByResourceId(resourceId);
	}

	/**
	 * 根据ResourceId更新
	*/
	public Integer updateByResourceId(ResourceInfo bean, String resourceId){
		return this.resourceInfoMapper.updateByResourceId(bean, resourceId);
	}

	/**
	 * 根据ResourceId删除
	*/
	public Integer deleteByResourceId(String resourceId){
		return this.resourceInfoMapper.deleteByResourceId(resourceId);
	}

	/**
	 * 按父节点集合批量更新父节点（限定节点类型）
	*/
	public Integer updateParentIdByParentIds(String newParentId, List<String> parentIds, Integer nodeType){
		if (parentIds == null || parentIds.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.updateParentIdByParentIds(newParentId, parentIds, nodeType);
	}

	/**
	 * 按资源ID集合批量更新父节点（限定节点类型）
	*/
	public Integer updateParentIdByResourceIds(String newParentId, List<String> resourceIds, Integer nodeType){
		if (resourceIds == null || resourceIds.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.updateParentIdByResourceIds(newParentId, resourceIds, nodeType);
	}

	/**
	 * 按资源ID集合批量删除
	*/
	public Integer deleteByResourceIds(List<String> resourceIds){
		if (resourceIds == null || resourceIds.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.deleteByResourceIds(resourceIds);
	}

	/**
	 * 统计每个父节点下的文件数量
	*/
	public List<Map<String, Object>> findFileCountGroupByParent(){
		return this.resourceInfoMapper.selectFileCountGroupByParent();
	}

	/**
	 * 批量更新目录排序
	*/
	public Integer updateSortBatch(List<ResourceInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.resourceInfoMapper.updateSortBatch(listBean);
	}

	/**
	 * 按资源ID集合批量查询
	 */
	public List<ResourceInfo> findListByResourceIds(List<String> resourceIds){
		if (resourceIds == null || resourceIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.resourceInfoMapper.selectByResourceIds(resourceIds);
	}

	/**
	 * 查询上传过文件的用户ID（去重）
	*/
	public List<Integer> findUploaderIds(){
		return this.resourceInfoMapper.selectUploaderIds();
	}

}
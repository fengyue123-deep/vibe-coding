package com.smart.campus.service.impl;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.DepartmentService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.DepartmentMapper;
import java.util.List;

/**
 * @Description: 院系表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("departmentService")
public class DepartmentServiceImpl implements DepartmentService {

	@Resource
	private DepartmentMapper<Department,DepartmentQuery> departmentMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<Department> findListByParam(DepartmentQuery query){
		return this.departmentMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(DepartmentQuery query){
		return this.departmentMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<Department> findListByPage(DepartmentQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<Department> list = this.findListByParam(query);
		PaginationResultVo<Department> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(Department bean){
		return this.departmentMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<Department> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.departmentMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<Department> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.departmentMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据DepartmentId查询
	*/
	public Department getByDepartmentId(Long departmentId){
		return this.departmentMapper.selectByDepartmentId(departmentId);
	}

	/**
	 * 根据DepartmentId更新
	*/
	public Integer updateByDepartmentId(Department bean, Long departmentId){
		return this.departmentMapper.updateByDepartmentId(bean, departmentId);
	}

	/**
	 * 根据DepartmentId删除
	*/
	public Integer deleteByDepartmentId(Long departmentId){
		return this.departmentMapper.deleteByDepartmentId(departmentId);
	}

	/**
	 * 批量更新排序
	*/
	public Integer updateSortBatch(List<Department> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.departmentMapper.updateSortBatch(listBean);
	}

	/**
	 * 根据DepartmentCode查询
	*/
	public Department getByDepartmentCode(String departmentCode){
		return this.departmentMapper.selectByDepartmentCode(departmentCode);
	}

	/**
	 * 根据DepartmentCode更新
	*/
	public Integer updateByDepartmentCode(Department bean, String departmentCode){
		return this.departmentMapper.updateByDepartmentCode(bean, departmentCode);
	}

	/**
	 * 根据DepartmentCode删除
	*/
	public Integer deleteByDepartmentCode(String departmentCode){
		return this.departmentMapper.deleteByDepartmentCode(departmentCode);
	}


}
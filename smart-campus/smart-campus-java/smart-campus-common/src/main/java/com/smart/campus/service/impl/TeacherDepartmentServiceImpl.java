package com.smart.campus.service.impl;
import com.smart.campus.entity.po.TeacherDepartment;
import com.smart.campus.entity.query.TeacherDepartmentQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.TeacherDepartmentService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.TeacherDepartmentMapper;
import java.util.List;

/**
 * @Description: 教师-院系关联表
 * @author: FengYue
 * @date: 2026/11/07
 */
@Service("teacherDepartmentService")
public class TeacherDepartmentServiceImpl implements TeacherDepartmentService {

	@Resource
	private TeacherDepartmentMapper<TeacherDepartment,TeacherDepartmentQuery> teacherDepartmentMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<TeacherDepartment> findListByParam(TeacherDepartmentQuery query){
		return this.teacherDepartmentMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(TeacherDepartmentQuery query){
		return this.teacherDepartmentMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<TeacherDepartment> findListByPage(TeacherDepartmentQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<TeacherDepartment> list = this.findListByParam(query);
		PaginationResultVo<TeacherDepartment> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(TeacherDepartment bean){
		return this.teacherDepartmentMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<TeacherDepartment> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherDepartmentMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<TeacherDepartment> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherDepartmentMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public TeacherDepartment getById(Long id){
		return this.teacherDepartmentMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(TeacherDepartment bean, Long id){
		return this.teacherDepartmentMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.teacherDepartmentMapper.deleteById(id);
	}

	/**
	 * 根据TeacherIdAndDepartmentId查询
	*/
	public TeacherDepartment getByTeacherIdAndDepartmentId(Long teacherId, Long departmentId){
		return this.teacherDepartmentMapper.selectByTeacherIdAndDepartmentId(teacherId, departmentId);
	}

	/**
	 * 根据TeacherIdAndDepartmentId更新
	*/
	public Integer updateByTeacherIdAndDepartmentId(TeacherDepartment bean, Long teacherId, Long departmentId){
		return this.teacherDepartmentMapper.updateByTeacherIdAndDepartmentId(bean, teacherId, departmentId);
	}

	/**
	 * 根据TeacherIdAndDepartmentId删除
	*/
	public Integer deleteByTeacherIdAndDepartmentId(Long teacherId, Long departmentId){
		return this.teacherDepartmentMapper.deleteByTeacherIdAndDepartmentId(teacherId, departmentId);
	}

	/**
	 * 根据TeacherId删除（教师院系关系全量重写时使用）
	*/
	public Integer deleteByTeacherId(Long teacherId){
		return this.teacherDepartmentMapper.deleteByTeacherId(teacherId);
	}

}

package com.smart.campus.service.impl;
import com.smart.campus.entity.po.TeacherClass;
import com.smart.campus.entity.query.TeacherClassQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.TeacherClassService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.TeacherClassMapper;
import java.util.List;

/**
 * @Description: 教师-班级关联表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("teacherClassService")
public class TeacherClassServiceImpl implements TeacherClassService {

	@Resource
	private TeacherClassMapper<TeacherClass,TeacherClassQuery> teacherClassMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<TeacherClass> findListByParam(TeacherClassQuery query){
		return this.teacherClassMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(TeacherClassQuery query){
		return this.teacherClassMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<TeacherClass> findListByPage(TeacherClassQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<TeacherClass> list = this.findListByParam(query);
		PaginationResultVo<TeacherClass> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(TeacherClass bean){
		return this.teacherClassMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<TeacherClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherClassMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<TeacherClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherClassMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public TeacherClass getById(Long id){
		return this.teacherClassMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(TeacherClass bean, Long id){
		return this.teacherClassMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.teacherClassMapper.deleteById(id);
	}

	/**
	 * 根据TeacherIdAndClassId查询
	*/
	public TeacherClass getByTeacherIdAndClassId(Long teacherId, Long classId){
		return this.teacherClassMapper.selectByTeacherIdAndClassId(teacherId, classId);
	}

	/**
	 * 根据TeacherIdAndClassId更新
	*/
	public Integer updateByTeacherIdAndClassId(TeacherClass bean, Long teacherId, Long classId){
		return this.teacherClassMapper.updateByTeacherIdAndClassId(bean, teacherId, classId);
	}

	/**
	 * 根据TeacherIdAndClassId删除
	*/
	public Integer deleteByTeacherIdAndClassId(Long teacherId, Long classId){
		return this.teacherClassMapper.deleteByTeacherIdAndClassId(teacherId, classId);
	}

	/**
	 * 根据TeacherId删除（教师带班关系全量重写时使用）
	*/
	public Integer deleteByTeacherId(Long teacherId){
		return this.teacherClassMapper.deleteByTeacherId(teacherId);
	}


}
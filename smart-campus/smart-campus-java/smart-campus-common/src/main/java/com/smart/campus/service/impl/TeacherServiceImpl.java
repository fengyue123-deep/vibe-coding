package com.smart.campus.service.impl;
import com.smart.campus.entity.po.Teacher;
import com.smart.campus.entity.query.TeacherQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.TeacherService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.TeacherMapper;
import java.util.List;

/**
 * @Description: 教师信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("teacherService")
public class TeacherServiceImpl implements TeacherService {

	@Resource
	private TeacherMapper<Teacher,TeacherQuery> teacherMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<Teacher> findListByParam(TeacherQuery query){
		return this.teacherMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(TeacherQuery query){
		return this.teacherMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<Teacher> findListByPage(TeacherQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<Teacher> list = this.findListByParam(query);
		PaginationResultVo<Teacher> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(Teacher bean){
		return this.teacherMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<Teacher> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<Teacher> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.teacherMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据UserId查询
	*/
	public Teacher getByUserId(Long userId){
		return this.teacherMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId更新
	*/
	public Integer updateByUserId(Teacher bean, Long userId){
		return this.teacherMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	*/
	public Integer deleteByUserId(Long userId){
		return this.teacherMapper.deleteByUserId(userId);
	}

	/**
	 * 根据TeacherNo查询
	*/
	public Teacher getByTeacherNo(String teacherNo){
		return this.teacherMapper.selectByTeacherNo(teacherNo);
	}

	/**
	 * 根据TeacherNo更新
	*/
	public Integer updateByTeacherNo(Teacher bean, String teacherNo){
		return this.teacherMapper.updateByTeacherNo(bean, teacherNo);
	}

	/**
	 * 根据TeacherNo删除
	*/
	public Integer deleteByTeacherNo(String teacherNo){
		return this.teacherMapper.deleteByTeacherNo(teacherNo);
	}


}
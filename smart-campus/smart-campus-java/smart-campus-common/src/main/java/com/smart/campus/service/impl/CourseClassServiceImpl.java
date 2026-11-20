package com.smart.campus.service.impl;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.CourseClassService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.CourseClassMapper;
import java.util.List;

/**
 * @Description: 课程-班级关联表（课程所属班级）
 * @author: FengYue
 * @date: 2026/11/19
 */
@Service("courseClassService")
public class CourseClassServiceImpl implements CourseClassService {

	@Resource
	private CourseClassMapper<CourseClass,CourseClassQuery> courseClassMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<CourseClass> findListByParam(CourseClassQuery query){
		return this.courseClassMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(CourseClassQuery query){
		return this.courseClassMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<CourseClass> findListByPage(CourseClassQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<CourseClass> list = this.findListByParam(query);
		PaginationResultVo<CourseClass> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(CourseClass bean){
		return this.courseClassMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<CourseClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseClassMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<CourseClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseClassMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public CourseClass getById(Long id){
		return this.courseClassMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(CourseClass bean, Long id){
		return this.courseClassMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.courseClassMapper.deleteById(id);
	}

	/**
	 * 根据CourseIdAndClassId查询
	*/
	public CourseClass getByCourseIdAndClassId(String courseId, Long classId){
		return this.courseClassMapper.selectByCourseIdAndClassId(courseId, classId);
	}

	/**
	 * 根据CourseIdAndClassId更新
	*/
	public Integer updateByCourseIdAndClassId(CourseClass bean, String courseId, Long classId){
		return this.courseClassMapper.updateByCourseIdAndClassId(bean, courseId, classId);
	}

	/**
	 * 根据CourseIdAndClassId删除
	*/
	public Integer deleteByCourseIdAndClassId(String courseId, Long classId){
		return this.courseClassMapper.deleteByCourseIdAndClassId(courseId, classId);
	}

	/**
	 * 按课程ID集合批量查询
	 */
	public List<CourseClass> findListByCourseIds(List<String> courseIds){
		if (courseIds == null || courseIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.courseClassMapper.selectByCourseIds(courseIds);
	}

	/**
	 * 按课程ID删除全部班级关联
	 */
	public Integer deleteByCourseId(String courseId){
		return this.courseClassMapper.deleteByCourseId(courseId);
	}


}
package com.smart.campus.service.impl;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.CourseResourceService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.CourseResourceMapper;
import java.util.List;

/**
 * @Description: 课程资源关联表（视频/课件/课后习题）
 * @author: FengYue
 * @date: 2026/11/19
 */
@Service("courseResourceService")
public class CourseResourceServiceImpl implements CourseResourceService {

	@Resource
	private CourseResourceMapper<CourseResource,CourseResourceQuery> courseResourceMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<CourseResource> findListByParam(CourseResourceQuery query){
		return this.courseResourceMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(CourseResourceQuery query){
		return this.courseResourceMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<CourseResource> findListByPage(CourseResourceQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<CourseResource> list = this.findListByParam(query);
		PaginationResultVo<CourseResource> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(CourseResource bean){
		return this.courseResourceMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<CourseResource> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseResourceMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<CourseResource> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseResourceMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public CourseResource getById(String id){
		return this.courseResourceMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(CourseResource bean, String id){
		return this.courseResourceMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(String id){
		return this.courseResourceMapper.deleteById(id);
	}

	/**
	 * 按课程ID删除全部资源关联
	 */
	public Integer deleteByCourseId(String courseId){
		return this.courseResourceMapper.deleteByCourseId(courseId);
	}


}
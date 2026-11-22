package com.smart.campus.service.impl;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.query.CourseInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.CourseInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.CourseInfoMapper;
import java.util.List;

/**
 * @Description: 课程信息表
 * @author: FengYue
 * @date: 2026/11/19
 */
@Service("courseInfoService")
public class CourseInfoServiceImpl implements CourseInfoService {

	@Resource
	private CourseInfoMapper<CourseInfo,CourseInfoQuery> courseInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<CourseInfo> findListByParam(CourseInfoQuery query){
		return this.courseInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(CourseInfoQuery query){
		return this.courseInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<CourseInfo> findListByPage(CourseInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<CourseInfo> list = this.findListByParam(query);
		PaginationResultVo<CourseInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(CourseInfo bean){
		return this.courseInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<CourseInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<CourseInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据CourseId查询
	*/
	public CourseInfo getByCourseId(String courseId){
		return this.courseInfoMapper.selectByCourseId(courseId);
	}

	/**
	 * 根据CourseId更新
	*/
	public Integer updateByCourseId(CourseInfo bean, String courseId){
		return this.courseInfoMapper.updateByCourseId(bean, courseId);
	}

	/**
	 * 根据CourseId删除
	*/
	public Integer deleteByCourseId(String courseId){
		return this.courseInfoMapper.deleteByCourseId(courseId);
	}

	/**
	 * 按课程ID集合批量查询
	*/
	public List<CourseInfo> findListByCourseIds(List<String> courseIds){
		if (courseIds == null || courseIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.courseInfoMapper.selectByCourseIds(courseIds);
	}


}
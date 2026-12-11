package com.smart.campus.service.impl;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.CourseLessonService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.CourseLessonMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 课程课时表
 * @author: FengYue
 * @date: 2026/11/19
 */
@Service("courseLessonService")
public class CourseLessonServiceImpl implements CourseLessonService {

	@Resource
	private CourseLessonMapper<CourseLesson,CourseLessonQuery> courseLessonMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<CourseLesson> findListByParam(CourseLessonQuery query){
		return this.courseLessonMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(CourseLessonQuery query){
		return this.courseLessonMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<CourseLesson> findListByPage(CourseLessonQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<CourseLesson> list = this.findListByParam(query);
		PaginationResultVo<CourseLesson> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(CourseLesson bean){
		return this.courseLessonMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<CourseLesson> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseLessonMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<CourseLesson> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseLessonMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据LessonId查询
	*/
	public CourseLesson getByLessonId(String lessonId){
		return this.courseLessonMapper.selectByLessonId(lessonId);
	}

	/**
	 * 根据LessonId更新
	*/
	public Integer updateByLessonId(CourseLesson bean, String lessonId){
		return this.courseLessonMapper.updateByLessonId(bean, lessonId);
	}

	/**
	 * 根据LessonId删除
	*/
	public Integer deleteByLessonId(String lessonId){
		return this.courseLessonMapper.deleteByLessonId(lessonId);
	}

	/**
	 * 按课程ID集合统计课时数量
	 */
	public List<Map<String, Object>> findCountGroupByCourseIds(List<String> courseIds){
		if (courseIds == null || courseIds.isEmpty()){
			return new ArrayList<>();
		}
		return this.courseLessonMapper.selectCountGroupByCourseIds(courseIds);
	}

	/**
	 * 按课程ID删除全部课时
	 */
	public Integer deleteByCourseId(String courseId){
		return this.courseLessonMapper.deleteByCourseId(courseId);
	}

	/**
	 * 按课时ID集合删除课时
	 */
	public Integer deleteByLessonIds(List<String> lessonIds){
		if (lessonIds == null || lessonIds.isEmpty()){
			return 0;
		}
		return this.courseLessonMapper.deleteByLessonIds(lessonIds);
	}


}
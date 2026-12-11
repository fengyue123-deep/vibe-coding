package com.smart.campus.service.impl;
import com.smart.campus.entity.po.StudentLessonProgress;
import com.smart.campus.entity.query.StudentLessonProgressQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.StudentLessonProgressService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.StudentLessonProgressMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Description: 学生课时学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
@Service("studentLessonProgressService")
public class StudentLessonProgressServiceImpl implements StudentLessonProgressService {

	@Resource
	private StudentLessonProgressMapper<StudentLessonProgress,StudentLessonProgressQuery> studentLessonProgressMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<StudentLessonProgress> findListByParam(StudentLessonProgressQuery query){
		return this.studentLessonProgressMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(StudentLessonProgressQuery query){
		return this.studentLessonProgressMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<StudentLessonProgress> findListByPage(StudentLessonProgressQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<StudentLessonProgress> list = this.findListByParam(query);
		PaginationResultVo<StudentLessonProgress> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(StudentLessonProgress bean){
		return this.studentLessonProgressMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<StudentLessonProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentLessonProgressMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<StudentLessonProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentLessonProgressMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public StudentLessonProgress getById(Long id){
		return this.studentLessonProgressMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(StudentLessonProgress bean, Long id){
		return this.studentLessonProgressMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.studentLessonProgressMapper.deleteById(id);
	}

	/**
	 * 根据StudentIdAndLessonId查询
	*/
	public StudentLessonProgress getByStudentIdAndLessonId(Long studentId, String lessonId){
		return this.studentLessonProgressMapper.selectByStudentIdAndLessonId(studentId, lessonId);
	}

	/**
	 * 根据StudentIdAndLessonId更新
	*/
	public Integer updateByStudentIdAndLessonId(StudentLessonProgress bean, Long studentId, String lessonId){
		return this.studentLessonProgressMapper.updateByStudentIdAndLessonId(bean, studentId, lessonId);
	}

	/**
	 * 根据StudentIdAndLessonId删除
	*/
	public Integer deleteByStudentIdAndLessonId(Long studentId, String lessonId){
		return this.studentLessonProgressMapper.deleteByStudentIdAndLessonId(studentId, lessonId);
	}

	/**
	 * 批量按 (studentId, lessonId) 增量累加学习进度
	*/
	public Integer upsertIncrementBatch(List<StudentLessonProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentLessonProgressMapper.upsertIncrementBatch(listBean);
	}

	/**
	 * 按 (studentId, courseId) 组合批量聚合课时进度
	*/
	public List<Map<String, Object>> findAggregateByStudentCoursePairs(List<Map<String, Object>> pairs){
		if (pairs == null || pairs.isEmpty()){
			return Collections.emptyList();
		}
		return this.studentLessonProgressMapper.selectAggregateByStudentCoursePairs(pairs);
	}

	/**
	 * 按课时ID集合删除课时学习进度
	*/
	public Integer deleteByLessonIds(List<String> lessonIds){
		if (lessonIds == null || lessonIds.isEmpty()){
			return 0;
		}
		return this.studentLessonProgressMapper.deleteByLessonIds(lessonIds);
	}


}
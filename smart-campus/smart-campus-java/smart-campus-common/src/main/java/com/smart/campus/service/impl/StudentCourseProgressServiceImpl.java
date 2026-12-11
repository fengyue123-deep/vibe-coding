package com.smart.campus.service.impl;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.StudentCourseProgressService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.StudentCourseProgressMapper;
import java.util.List;

/**
 * @Description: 学生课程学习进度表
 * @author: FengYue
 * @date: 2026/12/11
 */
@Service("studentCourseProgressService")
public class StudentCourseProgressServiceImpl implements StudentCourseProgressService {

	@Resource
	private StudentCourseProgressMapper<StudentCourseProgress,StudentCourseProgressQuery> studentCourseProgressMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<StudentCourseProgress> findListByParam(StudentCourseProgressQuery query){
		return this.studentCourseProgressMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(StudentCourseProgressQuery query){
		return this.studentCourseProgressMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<StudentCourseProgress> findListByPage(StudentCourseProgressQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<StudentCourseProgress> list = this.findListByParam(query);
		PaginationResultVo<StudentCourseProgress> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(StudentCourseProgress bean){
		return this.studentCourseProgressMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<StudentCourseProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentCourseProgressMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<StudentCourseProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentCourseProgressMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public StudentCourseProgress getById(Long id){
		return this.studentCourseProgressMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(StudentCourseProgress bean, Long id){
		return this.studentCourseProgressMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.studentCourseProgressMapper.deleteById(id);
	}

	/**
	 * 根据StudentIdAndCourseId查询
	*/
	public StudentCourseProgress getByStudentIdAndCourseId(Long studentId, String courseId){
		return this.studentCourseProgressMapper.selectByStudentIdAndCourseId(studentId, courseId);
	}

	/**
	 * 根据StudentIdAndCourseId更新
	*/
	public Integer updateByStudentIdAndCourseId(StudentCourseProgress bean, Long studentId, String courseId){
		return this.studentCourseProgressMapper.updateByStudentIdAndCourseId(bean, studentId, courseId);
	}

	/**
	 * 根据StudentIdAndCourseId删除
	*/
	public Integer deleteByStudentIdAndCourseId(Long studentId, String courseId){
		return this.studentCourseProgressMapper.deleteByStudentIdAndCourseId(studentId, courseId);
	}

	/**
	 * 批量写入课程进度（存在则覆盖汇总值）
	*/
	public Integer upsertBatch(List<StudentCourseProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentCourseProgressMapper.upsertBatch(listBean);
	}

	/**
	 * 批量刷新课程进度（课程编排变更后重算，学完时间可被清空）
	*/
	public Integer refreshBatch(List<StudentCourseProgress> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentCourseProgressMapper.refreshBatch(listBean);
	}


}
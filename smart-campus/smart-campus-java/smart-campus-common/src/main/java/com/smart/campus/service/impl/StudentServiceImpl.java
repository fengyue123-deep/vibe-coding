package com.smart.campus.service.impl;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.StudentService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.StudentMapper;
import java.util.List;

/**
 * @Description: 学生信息表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("studentService")
public class StudentServiceImpl implements StudentService {

	@Resource
	private StudentMapper<Student,StudentQuery> studentMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<Student> findListByParam(StudentQuery query){
		return this.studentMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(StudentQuery query){
		return this.studentMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<Student> findListByPage(StudentQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<Student> list = this.findListByParam(query);
		PaginationResultVo<Student> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(Student bean){
		return this.studentMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<Student> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<Student> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据UserId查询
	*/
	public Student getByUserId(Long userId){
		return this.studentMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId更新
	*/
	public Integer updateByUserId(Student bean, Long userId){
		return this.studentMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	*/
	public Integer deleteByUserId(Long userId){
		return this.studentMapper.deleteByUserId(userId);
	}

	/**
	 * 根据StudentNo查询
	*/
	public Student getByStudentNo(String studentNo){
		return this.studentMapper.selectByStudentNo(studentNo);
	}

	/**
	 * 根据StudentNo更新
	*/
	public Integer updateByStudentNo(Student bean, String studentNo){
		return this.studentMapper.updateByStudentNo(bean, studentNo);
	}

	/**
	 * 根据StudentNo删除
	*/
	public Integer deleteByStudentNo(String studentNo){
		return this.studentMapper.deleteByStudentNo(studentNo);
	}


}
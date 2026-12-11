package com.smart.campus.service.impl;
import com.smart.campus.entity.po.StudentLearnLog;
import com.smart.campus.entity.query.StudentLearnLogQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.StudentLearnLogService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.StudentLearnLogMapper;
import java.util.List;

/**
 * @Description: 学生学习记录日志表
 * @author: FengYue
 * @date: 2026/12/11
 */
@Service("studentLearnLogService")
public class StudentLearnLogServiceImpl implements StudentLearnLogService {

	@Resource
	private StudentLearnLogMapper<StudentLearnLog,StudentLearnLogQuery> studentLearnLogMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<StudentLearnLog> findListByParam(StudentLearnLogQuery query){
		return this.studentLearnLogMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(StudentLearnLogQuery query){
		return this.studentLearnLogMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<StudentLearnLog> findListByPage(StudentLearnLogQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<StudentLearnLog> list = this.findListByParam(query);
		PaginationResultVo<StudentLearnLog> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(StudentLearnLog bean){
		return this.studentLearnLogMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<StudentLearnLog> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentLearnLogMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<StudentLearnLog> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.studentLearnLogMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public StudentLearnLog getById(Long id){
		return this.studentLearnLogMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(StudentLearnLog bean, Long id){
		return this.studentLearnLogMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.studentLearnLogMapper.deleteById(id);
	}

	/**
	 * 按课时ID集合删除学习记录
	*/
	public Integer deleteByLessonIds(List<String> lessonIds){
		if (lessonIds == null || lessonIds.isEmpty()){
			return 0;
		}
		return this.studentLearnLogMapper.deleteByLessonIds(lessonIds);
	}


}
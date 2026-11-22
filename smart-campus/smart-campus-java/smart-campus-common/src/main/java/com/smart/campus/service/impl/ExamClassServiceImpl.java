package com.smart.campus.service.impl;
import com.smart.campus.entity.po.ExamClass;
import com.smart.campus.entity.query.ExamClassQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.ExamClassService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.ExamClassMapper;
import java.util.List;

/**
 * @Description: 考试-班级关联表
 * @author: FengYue
 * @date: 2026/11/20
 */
@Service("examClassService")
public class ExamClassServiceImpl implements ExamClassService {

	@Resource
	private ExamClassMapper<ExamClass,ExamClassQuery> examClassMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<ExamClass> findListByParam(ExamClassQuery query){
		return this.examClassMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(ExamClassQuery query){
		return this.examClassMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<ExamClass> findListByPage(ExamClassQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<ExamClass> list = this.findListByParam(query);
		PaginationResultVo<ExamClass> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(ExamClass bean){
		return this.examClassMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<ExamClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.examClassMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<ExamClass> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.examClassMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public ExamClass getById(Long id){
		return this.examClassMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(ExamClass bean, Long id){
		return this.examClassMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.examClassMapper.deleteById(id);
	}

	/**
	 * 根据ExamIdAndClassId查询
	*/
	public ExamClass getByExamIdAndClassId(String examId, Long classId){
		return this.examClassMapper.selectByExamIdAndClassId(examId, classId);
	}

	/**
	 * 根据ExamIdAndClassId更新
	*/
	public Integer updateByExamIdAndClassId(ExamClass bean, String examId, Long classId){
		return this.examClassMapper.updateByExamIdAndClassId(bean, examId, classId);
	}

	/**
	 * 根据ExamIdAndClassId删除
	*/
	public Integer deleteByExamIdAndClassId(String examId, Long classId){
		return this.examClassMapper.deleteByExamIdAndClassId(examId, classId);
	}

	/**
	 * 按考试ID集合批量查询
	*/
	public List<ExamClass> findListByExamIds(List<String> examIds){
		if (examIds == null || examIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.examClassMapper.selectByExamIds(examIds);
	}

	/**
	 * 根据ExamId删除
	*/
	public Integer deleteByExamId(String examId){
		return this.examClassMapper.deleteByExamId(examId);
	}


}
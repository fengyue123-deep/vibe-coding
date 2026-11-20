package com.smart.campus.service.impl;
import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.ClassInfoService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.ClassInfoMapper;
import java.util.List;

/**
 * @Description: 班级表
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("classInfoService")
public class ClassInfoServiceImpl implements ClassInfoService {

	@Resource
	private ClassInfoMapper<ClassInfo,ClassInfoQuery> classInfoMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<ClassInfo> findListByParam(ClassInfoQuery query){
		return this.classInfoMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(ClassInfoQuery query){
		return this.classInfoMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<ClassInfo> findListByPage(ClassInfoQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<ClassInfo> list = this.findListByParam(query);
		PaginationResultVo<ClassInfo> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(ClassInfo bean){
		return this.classInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<ClassInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.classInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<ClassInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.classInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据ClassId查询
	*/
	public ClassInfo getByClassId(Long classId){
		return this.classInfoMapper.selectByClassId(classId);
	}

	/**
	 * 根据ClassId更新
	*/
	public Integer updateByClassId(ClassInfo bean, Long classId){
		return this.classInfoMapper.updateByClassId(bean, classId);
	}

	/**
	 * 根据ClassId删除
	*/
	public Integer deleteByClassId(Long classId){
		return this.classInfoMapper.deleteByClassId(classId);
	}

	/**
	 * 根据ClassCode查询
	*/
	public ClassInfo getByClassCode(String classCode){
		return this.classInfoMapper.selectByClassCode(classCode);
	}

	/**
	 * 根据ClassCode更新
	*/
	public Integer updateByClassCode(ClassInfo bean, String classCode){
		return this.classInfoMapper.updateByClassCode(bean, classCode);
	}

	/**
	 * 根据ClassCode删除
	*/
	public Integer deleteByClassCode(String classCode){
		return this.classInfoMapper.deleteByClassCode(classCode);
	}

	/**
	 * 按班级ID集合批量查询
	 */
	public List<ClassInfo> findListByClassIds(List<Long> classIds){
		if (classIds == null || classIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.classInfoMapper.selectByClassIds(classIds);
	}

	/**
	 * 批量更新排序（拖拽排序）
	*/
	public Integer updateSortBatch(List<ClassInfo> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.classInfoMapper.updateSortBatch(listBean);
	}


}
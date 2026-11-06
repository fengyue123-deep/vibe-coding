package com.smart.campus.service.impl;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.SysUserService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.SysUserMapper;
import java.util.List;

/**
 * @Description: 用户表（管理员/教师/学生共用）
 * @author: FengYue
 * @date: 2026/08/22
 */
@Service("sysUserService")
public class SysUserServiceImpl implements SysUserService {

	@Resource
	private SysUserMapper<SysUser,SysUserQuery> sysUserMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<SysUser> findListByParam(SysUserQuery query){
		return this.sysUserMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(SysUserQuery query){
		return this.sysUserMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<SysUser> findListByPage(SysUserQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<SysUser> list = this.findListByParam(query);
		PaginationResultVo<SysUser> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(SysUser bean){
		return this.sysUserMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<SysUser> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysUserMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<SysUser> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysUserMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据UserId查询
	*/
	public SysUser getByUserId(Long userId){
		return this.sysUserMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId更新
	*/
	public Integer updateByUserId(SysUser bean, Long userId){
		return this.sysUserMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	*/
	public Integer deleteByUserId(Long userId){
		return this.sysUserMapper.deleteByUserId(userId);
	}

	/**
	 * 根据Username查询
	*/
	public SysUser getByUsername(String username){
		return this.sysUserMapper.selectByUsername(username);
	}

	/**
	 * 根据Username更新
	*/
	public Integer updateByUsername(SysUser bean, String username){
		return this.sysUserMapper.updateByUsername(bean, username);
	}

	/**
	 * 根据Username删除
	*/
	public Integer deleteByUsername(String username){
		return this.sysUserMapper.deleteByUsername(username);
	}

	/**
	 * 根据UserId集合批量查询
	*/
	public List<SysUser> findListByUserIds(List<Long> userIds){
		if (userIds == null || userIds.isEmpty()){
			return new java.util.ArrayList<>();
		}
		return this.sysUserMapper.selectByUserIds(userIds);
	}


}
package com.smart.campus.service.impl;
import com.smart.campus.entity.po.SysRoleMenu;
import com.smart.campus.entity.query.SysRoleMenuQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.SysRoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.SysRoleMenuMapper;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 角色-菜单关联表
 * @author: FengYue
 * @date: 2026/11/22
 */
@Service("sysRoleMenuService")
public class SysRoleMenuServiceImpl implements SysRoleMenuService {

	@Resource
	private SysRoleMenuMapper<SysRoleMenu,SysRoleMenuQuery> sysRoleMenuMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<SysRoleMenu> findListByParam(SysRoleMenuQuery query){
		return this.sysRoleMenuMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(SysRoleMenuQuery query){
		return this.sysRoleMenuMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<SysRoleMenu> findListByPage(SysRoleMenuQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<SysRoleMenu> list = this.findListByParam(query);
		PaginationResultVo<SysRoleMenu> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(SysRoleMenu bean){
		return this.sysRoleMenuMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<SysRoleMenu> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysRoleMenuMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<SysRoleMenu> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysRoleMenuMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据Id查询
	*/
	public SysRoleMenu getById(Long id){
		return this.sysRoleMenuMapper.selectById(id);
	}

	/**
	 * 根据Id更新
	*/
	public Integer updateById(SysRoleMenu bean, Long id){
		return this.sysRoleMenuMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	*/
	public Integer deleteById(Long id){
		return this.sysRoleMenuMapper.deleteById(id);
	}

	/**
	 * 根据RoleTypeAndMenuId查询
	*/
	public SysRoleMenu getByRoleTypeAndMenuId(Integer roleType, Long menuId){
		return this.sysRoleMenuMapper.selectByRoleTypeAndMenuId(roleType, menuId);
	}

	/**
	 * 根据RoleTypeAndMenuId更新
	*/
	public Integer updateByRoleTypeAndMenuId(SysRoleMenu bean, Integer roleType, Long menuId){
		return this.sysRoleMenuMapper.updateByRoleTypeAndMenuId(bean, roleType, menuId);
	}

	/**
	 * 根据RoleTypeAndMenuId删除
	*/
	public Integer deleteByRoleTypeAndMenuId(Integer roleType, Long menuId){
		return this.sysRoleMenuMapper.deleteByRoleTypeAndMenuId(roleType, menuId);
	}

	/**
	 * 根据RoleType删除（角色授权重置时清空）
	*/
	public Integer deleteByRoleType(Integer roleType){
		return this.sysRoleMenuMapper.deleteByRoleType(roleType);
	}

	/**
	 * 根据MenuId删除（菜单删除时清理授权关联）
	*/
	public Integer deleteByMenuId(Long menuId){
		return this.sysRoleMenuMapper.deleteByMenuId(menuId);
	}

	/**
	 * 覆盖式保存角色菜单授权：先清空该角色全部授权，再批量写入（事务内完成）
	*/
	@Transactional(rollbackFor = Exception.class)
	public void saveRoleMenuGrant(Integer roleType, List<Long> menuIds){
		this.sysRoleMenuMapper.deleteByRoleType(roleType);
		if (menuIds == null || menuIds.isEmpty()){
			return;
		}
		Date now = new Date();
		List<SysRoleMenu> listBean = menuIds.stream()
				.filter(Objects::nonNull)
				.distinct()
				.map(menuId -> {
					SysRoleMenu bean = new SysRoleMenu();
					bean.setRoleType(roleType);
					bean.setMenuId(menuId);
					bean.setCreateTime(now);
					return bean;
				})
				.collect(Collectors.toList());
		this.sysRoleMenuMapper.insertBatch(listBean);
	}


}
package com.smart.campus.service.impl;
import com.smart.campus.entity.po.SysMenu;
import com.smart.campus.entity.query.SysMenuQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.SysMenuService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.SysMenuMapper;
import java.util.List;

/**
 * @Description: 菜单权限表
 * @author: FengYue
 * @date: 2026/11/22
 */
@Service("sysMenuService")
public class SysMenuServiceImpl implements SysMenuService {

	@Resource
	private SysMenuMapper<SysMenu,SysMenuQuery> sysMenuMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<SysMenu> findListByParam(SysMenuQuery query){
		return this.sysMenuMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(SysMenuQuery query){
		return this.sysMenuMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<SysMenu> findListByPage(SysMenuQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<SysMenu> list = this.findListByParam(query);
		PaginationResultVo<SysMenu> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(SysMenu bean){
		return this.sysMenuMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<SysMenu> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysMenuMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<SysMenu> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.sysMenuMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据MenuId查询
	*/
	public SysMenu getByMenuId(Long menuId){
		return this.sysMenuMapper.selectByMenuId(menuId);
	}

	/**
	 * 根据MenuId更新
	*/
	public Integer updateByMenuId(SysMenu bean, Long menuId){
		return this.sysMenuMapper.updateByMenuId(bean, menuId);
	}

	/**
	 * 根据MenuId删除
	*/
	public Integer deleteByMenuId(Long menuId){
		return this.sysMenuMapper.deleteByMenuId(menuId);
	}


}
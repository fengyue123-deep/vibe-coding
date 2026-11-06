package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.DepartmentSaveDTO;
import com.smart.campus.admin.entity.vo.DepartmentVO;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.DepartmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

/**
 * 院系管理业务编排
 * 负责院系编码唯一性校验、PO 转 VO、组合 Service 调用。
 */
@Service
public class DepartmentAdminBiz {

    @Resource
    private DepartmentService departmentService;

    /**
     * 分页查询院系列表
     */
    public PaginationResultVo<DepartmentVO> loadDataList(DepartmentQuery query) {
        // 列表按排序字段升序返回，供前端拖拽排序后回显顺序
        if (query.getOrderBy() == null || query.getOrderBy().isEmpty()) {
            query.setOrderBy("sort asc, department_id asc");
        }
        PaginationResultVo<Department> page = departmentService.findListByPage(query);
        List<DepartmentVO> voList = page.getList().stream()
                .map(this::convert)
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 新增院系（编码唯一校验）
     */
    public void add(DepartmentSaveDTO dto) throws BusinessException {
        if (departmentService.getByDepartmentCode(dto.getDepartmentCode()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        Department bean = new Department();
        BeanUtils.copyProperties(dto, bean);
        Date now = new Date();
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        // 表单不再维护排序，新增默认排在末尾（当前总数 + 1）
        if (bean.getSort() == null) {
            Integer count = departmentService.findCountByParam(new DepartmentQuery());
            bean.setSort(count == null ? 1 : count + 1);
        }
        departmentService.add(bean);
    }

    /**
     * 修改院系（编码唯一校验，排除自身）
     */
    public void update(DepartmentSaveDTO dto) throws BusinessException {
        Department exist = departmentService.getByDepartmentCode(dto.getDepartmentCode());
        if (exist != null && !exist.getDepartmentId().equals(dto.getDepartmentId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        Department bean = new Department();
        BeanUtils.copyProperties(dto, bean);
        bean.setUpdateTime(new Date());
        departmentService.updateByDepartmentId(bean, dto.getDepartmentId());
    }

    /**
     * 删除院系
     */
    public void delete(Long departmentId) {
        departmentService.deleteByDepartmentId(departmentId);
    }

    /**
     * 院系详情
     */
    public DepartmentVO detail(Long departmentId) {
        return convert(departmentService.getByDepartmentId(departmentId));
    }

    /**
     * 启用院系下拉选项（专业 / 班级等模块复用）
     */
    public List<DepartmentVO> getDepartmentOptions() {
        DepartmentQuery query = new DepartmentQuery();
        query.setStatus(1);
        return departmentService.findListByParam(query).stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    /**
     * 拖拽排序：按传入顺序从 1 递增重写 sort，一次事务批量提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSort(List<Long> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return;
        }
        List<Department> beans = new ArrayList<>(departmentIds.size());
        int sort = 1;
        for (Long departmentId : departmentIds) {
            Department bean = new Department();
            bean.setDepartmentId(departmentId);
            bean.setSort(sort++);
            beans.add(bean);
        }
        departmentService.updateSortBatch(beans);
    }

    private DepartmentVO convert(Department po) {
        DepartmentVO vo = new DepartmentVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }
}

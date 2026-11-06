package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.MajorSaveDTO;
import com.smart.campus.admin.entity.vo.MajorVO;
import com.smart.campus.entity.po.Department;
import com.smart.campus.entity.po.Major;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.DepartmentService;
import com.smart.campus.service.MajorService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

/**
 * 专业管理业务编排
 * 负责专业编码唯一性校验、PO 转 VO（关联院系名称）、组合 Service 调用。
 */
@Service
public class MajorAdminBiz {

    @Resource
    private MajorService majorService;

    @Resource
    private DepartmentService departmentService;

    /**
     * 分页查询专业列表
     */
    public PaginationResultVo<MajorVO> loadDataList(MajorQuery query) {
        // 列表按排序字段升序返回，供前端拖拽排序后回显顺序
        if (query.getOrderBy() == null || query.getOrderBy().isEmpty()) {
            query.setOrderBy("sort asc, major_id asc");
        }
        PaginationResultVo<Major> page = majorService.findListByPage(query);
        // 一次查询取回院系名映射，避免逐行查询院系（N+1）
        Map<Long, String> departmentNameMap = loadDepartmentNameMap();
        List<MajorVO> voList = page.getList().stream()
                .map(po -> convert(po, po.getDepartmentId() == null ? null : departmentNameMap.get(po.getDepartmentId())))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 新增专业（编码唯一校验）
     */
    public void add(MajorSaveDTO dto) throws BusinessException {
        if (majorService.getByMajorCode(dto.getMajorCode()) != null) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        Major bean = new Major();
        BeanUtils.copyProperties(dto, bean);
        Date now = new Date();
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        // 表单不再维护排序，新增默认排在末尾（当前总数 + 1）
        if (bean.getSort() == null) {
            Integer count = majorService.findCountByParam(new MajorQuery());
            bean.setSort(count == null ? 1 : count + 1);
        }
        majorService.add(bean);
    }

    /**
     * 修改专业（编码唯一校验，排除自身）
     */
    public void update(MajorSaveDTO dto) throws BusinessException {
        Major exist = majorService.getByMajorCode(dto.getMajorCode());
        if (exist != null && !exist.getMajorId().equals(dto.getMajorId())) {
            throw new BusinessException(ResponseCodeEnum.CODE_601);
        }
        Major bean = new Major();
        BeanUtils.copyProperties(dto, bean);
        bean.setUpdateTime(new Date());
        majorService.updateByMajorId(bean, dto.getMajorId());
    }

    /**
     * 删除专业
     */
    public void delete(Long majorId) {
        majorService.deleteByMajorId(majorId);
    }

    /**
     * 专业详情
     */
    public MajorVO detail(Long majorId) {
        Major po = majorService.getByMajorId(majorId);
        if (po == null) {
            return null;
        }
        String departmentName = null;
        if (po.getDepartmentId() != null) {
            Department department = departmentService.getByDepartmentId(po.getDepartmentId());
            departmentName = department == null ? null : department.getDepartmentName();
        }
        return convert(po, departmentName);
    }

    /**
     * 拖拽排序：按传入顺序从 1 递增重写 sort，一次事务批量提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveSort(List<Long> majorIds) {
        if (majorIds == null || majorIds.isEmpty()) {
            return;
        }
        List<Major> beans = new ArrayList<>(majorIds.size());
        int sort = 1;
        for (Long majorId : majorIds) {
            Major bean = new Major();
            bean.setMajorId(majorId);
            bean.setSort(sort++);
            beans.add(bean);
        }
        majorService.updateSortBatch(beans);
    }

    /**
     * 院系ID → 院系名称 映射（列表展示所属院系名用）
     */
    private Map<Long, String> loadDepartmentNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Department department : departmentService.findListByParam(new DepartmentQuery())) {
            map.put(department.getDepartmentId(), department.getDepartmentName());
        }
        return map;
    }

    private MajorVO convert(Major po, String departmentName) {
        MajorVO vo = new MajorVO();
        BeanUtils.copyProperties(po, vo);
        vo.setDepartmentName(departmentName);
        return vo;
    }
}

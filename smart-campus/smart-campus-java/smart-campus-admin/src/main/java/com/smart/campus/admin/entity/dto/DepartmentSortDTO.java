package com.smart.campus.admin.entity.dto;

import java.util.List;

/**
 * 院系拖拽排序入参
 * departmentIds 为拖拽后的顺序，下标从 0 开始，对应排序 1 递增。
 */
public class DepartmentSortDTO {

    /**
     * 拖拽后的院系ID顺序
     */
    private List<Long> departmentIds;

    public List<Long> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }
}

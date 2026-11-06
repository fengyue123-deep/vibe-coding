package com.smart.campus.admin.entity.dto;

import java.util.List;

/**
 * 班级拖拽排序入参
 * classIds 为拖拽后的顺序，下标从 0 开始，对应排序 1 递增。
 */
public class ClassSortDTO {

    /**
     * 拖拽后的班级ID顺序
     */
    private List<Long> classIds;

    public List<Long> getClassIds() {
        return classIds;
    }

    public void setClassIds(List<Long> classIds) {
        this.classIds = classIds;
    }
}

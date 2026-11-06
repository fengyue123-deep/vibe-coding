package com.smart.campus.admin.entity.dto;

import java.util.List;

/**
 * 专业拖拽排序入参
 * majorIds 为拖拽后的顺序，下标从 0 开始，对应排序 1 递增。
 */
public class MajorSortDTO {

    /**
     * 拖拽后的专业ID顺序
     */
    private List<Long> majorIds;

    public List<Long> getMajorIds() {
        return majorIds;
    }

    public void setMajorIds(List<Long> majorIds) {
        this.majorIds = majorIds;
    }
}

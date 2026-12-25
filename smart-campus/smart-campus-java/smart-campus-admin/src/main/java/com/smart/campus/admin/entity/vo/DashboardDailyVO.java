package com.smart.campus.admin.entity.vo;

/**
 * 管理端数据看板 - 每日学习人次视图对象
 */
public class DashboardDailyVO {

    /**
     * 日期（yyyy-MM-dd）
     */
    private String date;

    /**
     * 当日学习人次
     */
    private Integer value;

    public DashboardDailyVO() {
    }

    public DashboardDailyVO(String date, Integer value) {
        this.date = date;
        this.value = value;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }
}

package com.smart.campus.admin.entity.vo;

/**
 * 下拉选项视图对象
 * 供班级表单的院系 / 专业 / 教师 / 学生下拉复用，只返回 ID 与展示名称。
 */
public class ClassOptionVO {

    /**
     * 选项ID
     */
    private Long id;

    /**
     * 选项展示名称
     */
    private String name;

    public ClassOptionVO() {
    }

    public ClassOptionVO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

package com.smart.campus.web.entity.vo;

/**
 * 学生端题目选项（不暴露是否为正确项）
 */
public class ExamQuestionOptionWebVO {

    /**
     * 选项标识：A/B/C/D…
     */
    private String optionLabel;

    /**
     * 选项内容
     */
    private String optionContent;

    /**
     * 排序
     */
    private Integer sortOrder;

    public String getOptionLabel() {
        return optionLabel;
    }

    public void setOptionLabel(String optionLabel) {
        this.optionLabel = optionLabel;
    }

    public String getOptionContent() {
        return optionContent;
    }

    public void setOptionContent(String optionContent) {
        this.optionContent = optionContent;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}

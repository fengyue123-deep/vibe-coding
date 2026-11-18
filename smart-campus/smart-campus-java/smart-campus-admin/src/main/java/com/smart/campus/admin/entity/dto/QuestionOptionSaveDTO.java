package com.smart.campus.admin.entity.dto;

/**
 * 题目选项写操作入参
 * 选项标识由后端按顺序自动生成（A/B/C…），前端只需提交选项内容与是否正确。
 */
public class QuestionOptionSaveDTO {

    /**
     * 选项内容
     */
    private String optionContent;

    /**
     * 是否正确项：1是 0否
     */
    private Integer isCorrect;

    public String getOptionContent() {
        return optionContent;
    }

    public void setOptionContent(String optionContent) {
        this.optionContent = optionContent;
    }

    public Integer getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Integer isCorrect) {
        this.isCorrect = isCorrect;
    }
}

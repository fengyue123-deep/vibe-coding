package com.smart.campus.web.entity.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生端未读消息统计视图对象
 */
public class MessageUnreadWebVO {

    /**
     * 未读总数
     */
    private Integer totalCount;

    /**
     * 各类型未读数
     */
    private List<MessageTypeUnreadWebVO> types = new ArrayList<>();

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public List<MessageTypeUnreadWebVO> getTypes() {
        return types;
    }

    public void setTypes(List<MessageTypeUnreadWebVO> types) {
        this.types = types;
    }
}

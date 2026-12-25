package com.smart.campus.enums;

/**
 * 站内消息类型枚举
 * 与 message_info.message_type / message_receive.message_type 保持一致。
 */
public enum MessageTypeEnum {
    COURSE_NOTICE(1, "课程通知"),
    EXAM_ARRANGE(2, "考试安排"),
    HOMEWORK_GRADE(3, "课后习题批阅"),
    EXAM_GRADE(4, "考试批阅"),
    ANNOUNCEMENT(5, "公告消息");

    private final Integer type;
    private final String desc;

    MessageTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}

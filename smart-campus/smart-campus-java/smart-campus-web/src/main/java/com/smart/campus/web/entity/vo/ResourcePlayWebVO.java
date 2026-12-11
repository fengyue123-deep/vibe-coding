package com.smart.campus.web.entity.vo;

/**
 * 学生端视频播放凭证
 * 播放器无法携带 studentToken，返回短期凭证用于换取视频流；hls 标识是否可走切片播放。
 */
public class ResourcePlayWebVO {

    /**
     * 播放凭证
     */
    private String ticket;

    /**
     * 是否可走 HLS 切片播放
     */
    private Boolean hls;

    public String getTicket() {
        return ticket;
    }

    public void setTicket(String ticket) {
        this.ticket = ticket;
    }

    public Boolean getHls() {
        return hls;
    }

    public void setHls(Boolean hls) {
        this.hls = hls;
    }
}

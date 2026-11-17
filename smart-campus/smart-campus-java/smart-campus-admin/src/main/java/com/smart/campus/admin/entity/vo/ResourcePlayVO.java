package com.smart.campus.admin.entity.vo;

/**
 * 视频播放凭证视图对象
 * 凭证用于访问视频流；hls 标识该资源是否已生成 HLS 切片（可走切片播放）。
 */
public class ResourcePlayVO {

    /**
     * 播放凭证
     */
    private String ticket;

    /**
     * 是否支持 HLS 播放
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

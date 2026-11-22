package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
/**
 * @Description: 系统公告表mapper
 * @author: FengYue
 * @date: 2026/11/22
 */
public interface SysNoticeMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据NoticeId查询
	*/
	T selectByNoticeId(@Param("noticeId")String noticeId);

	/**
	 * 根据NoticeId更新
	*/
	Integer updateByNoticeId(@Param("bean")T t,@Param("noticeId")String noticeId);

	/**
	 * 根据NoticeId删除
	*/
	Integer deleteByNoticeId(@Param("noticeId")String noticeId);

}
package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 学生学习记录日志表mapper
 * @author: FengYue
 * @date: 2026/12/11
 */
public interface StudentLearnLogMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据Id查询
	*/
	T selectById(@Param("id")Long id);

	/**
	 * 根据Id更新
	*/
	Integer updateById(@Param("bean")T t,@Param("id")Long id);

	/**
	 * 根据Id删除
	*/
	Integer deleteById(@Param("id")Long id);

	/**
	 * 按课时ID集合删除学习记录
	*/
	Integer deleteByLessonIds(@Param("lessonIds") List<String> lessonIds);

}
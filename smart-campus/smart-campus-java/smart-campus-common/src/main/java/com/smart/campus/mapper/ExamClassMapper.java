package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @Description: 考试-班级关联表mapper
 * @author: FengYue
 * @date: 2026/11/20
 */
public interface ExamClassMapper<T, P> extends BaseMapper<T, P>{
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
	 * 根据ExamIdAndClassId查询
	*/
	T selectByExamIdAndClassId(@Param("examId")String examId, @Param("classId")Long classId);

	/**
	 * 根据ExamIdAndClassId更新
	*/
	Integer updateByExamIdAndClassId(@Param("bean")T t,@Param("examId")String examId, @Param("classId")Long classId);

	/**
	 * 根据ExamIdAndClassId删除
	*/
	Integer deleteByExamIdAndClassId(@Param("examId")String examId, @Param("classId")Long classId);

	/**
	 * 根据ExamId集合批量查询
	*/
	List<T> selectByExamIds(@Param("examIds")List<String> examIds);

	/**
	 * 根据ExamId删除
	*/
	Integer deleteByExamId(@Param("examId")String examId);

}
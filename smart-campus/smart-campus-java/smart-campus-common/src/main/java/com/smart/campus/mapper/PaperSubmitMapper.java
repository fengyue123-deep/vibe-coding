package com.smart.campus.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @Description: 答题提交表（考试/课后习题通用）mapper
 * @author: FengYue
 * @date: 2026/12/14
 */
public interface PaperSubmitMapper<T, P> extends BaseMapper<T, P>{
	/**
	 * 根据SubmitId查询
	*/
	T selectBySubmitId(@Param("submitId")String submitId);

	/**
	 * 根据SubmitId更新
	*/
	Integer updateBySubmitId(@Param("bean")T t,@Param("submitId")String submitId);

	/**
	 * 根据SubmitId删除
	*/
	Integer deleteBySubmitId(@Param("submitId")String submitId);

	/**
	 * 根据StudentIdAndExamId查询
	*/
	T selectByStudentIdAndExamId(@Param("studentId")Long studentId, @Param("examId")String examId);

	/**
	 * 根据StudentIdAndExamId更新
	*/
	Integer updateByStudentIdAndExamId(@Param("bean")T t,@Param("studentId")Long studentId, @Param("examId")String examId);

	/**
	 * 根据StudentIdAndExamId删除
	*/
	Integer deleteByStudentIdAndExamId(@Param("studentId")Long studentId, @Param("examId")String examId);

	/**
	 * 根据StudentIdAndCourseResourceId查询
	*/
	T selectByStudentIdAndCourseResourceId(@Param("studentId")Long studentId, @Param("courseResourceId")String courseResourceId);

	/**
	 * 根据StudentIdAndCourseResourceId更新
	*/
	Integer updateByStudentIdAndCourseResourceId(@Param("bean")T t,@Param("studentId")Long studentId, @Param("courseResourceId")String courseResourceId);

	/**
	 * 根据StudentIdAndCourseResourceId删除
	*/
	Integer deleteByStudentIdAndCourseResourceId(@Param("studentId")Long studentId, @Param("courseResourceId")String courseResourceId);

	/**
	 * 按学生ID与考试ID集合批量查询
	*/
	List<T> selectByStudentIdAndExamIds(@Param("studentId")Long studentId, @Param("examIds")List<String> examIds);

	/**
	 * 按提交ID集合批量查询
	*/
	List<T> selectBySubmitIds(@Param("submitIds")List<String> submitIds);

}
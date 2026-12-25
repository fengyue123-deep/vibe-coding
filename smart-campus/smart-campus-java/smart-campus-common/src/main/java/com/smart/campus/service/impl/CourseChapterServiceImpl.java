package com.smart.campus.service.impl;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.query.SimplePage;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.PageSize;
import com.smart.campus.service.CourseChapterService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.smart.campus.mapper.CourseChapterMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 课程章节表
 * @author: FengYue
 * @date: 2026/11/19
 */
@Service("courseChapterService")
public class CourseChapterServiceImpl implements CourseChapterService {

	@Resource
	private CourseChapterMapper<CourseChapter,CourseChapterQuery> courseChapterMapper;
	/**
	 * 根据条件查询列表
	*/
	public List<CourseChapter> findListByParam(CourseChapterQuery query){
		return this.courseChapterMapper.selectList(query);
	}

	/**
	 * 根据条件查询数量
	*/
	public Integer findCountByParam(CourseChapterQuery query){
		return this.courseChapterMapper.selectCount(query);
	}

	/**
	 * 分页查询
	*/
	public PaginationResultVo<CourseChapter> findListByPage(CourseChapterQuery query){
		Integer count = this.findCountByParam(query);
		Integer pageSize = query.getPageSize() == null ? PageSize.SIZE15.getSize() : query.getPageSize();
		SimplePage page = new SimplePage(query.getPageNo(), count, pageSize);
		query.setSimplePage(page);
		List<CourseChapter> list = this.findListByParam(query);
		PaginationResultVo<CourseChapter> result = new PaginationResultVo(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	*/
	public Integer add(CourseChapter bean){
		return this.courseChapterMapper.insert(bean);
	}

	/**
	 * 批量新增
	*/
	public Integer addBatch(List<CourseChapter> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseChapterMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或修改
	*/
	public Integer addOrUpdateBatch(List<CourseChapter> listBean){
		if (listBean == null || listBean.isEmpty()){
			return 0;
		}
		return this.courseChapterMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 根据ChapterId查询
	*/
	public CourseChapter getByChapterId(String chapterId){
		return this.courseChapterMapper.selectByChapterId(chapterId);
	}

	/**
	 * 根据ChapterId更新
	*/
	public Integer updateByChapterId(CourseChapter bean, String chapterId){
		return this.courseChapterMapper.updateByChapterId(bean, chapterId);
	}

	/**
	 * 根据ChapterId删除
	*/
	public Integer deleteByChapterId(String chapterId){
		return this.courseChapterMapper.deleteByChapterId(chapterId);
	}

	/**
	 * 按课程ID集合批量查询章节
	 */
	public List<CourseChapter> findListByCourseIds(List<String> courseIds){
		if (courseIds == null || courseIds.isEmpty()){
			return new ArrayList<>();
		}
		return this.courseChapterMapper.selectByCourseIds(courseIds);
	}

	/**
	 * 按课程ID集合统计章节数量
	 */
	public List<Map<String, Object>> findCountGroupByCourseIds(List<String> courseIds){
		if (courseIds == null || courseIds.isEmpty()){
			return new ArrayList<>();
		}
		return this.courseChapterMapper.selectCountGroupByCourseIds(courseIds);
	}

	/**
	 * 按课程ID删除全部章节
	 */
	public Integer deleteByCourseId(String courseId){
		return this.courseChapterMapper.deleteByCourseId(courseId);
	}

	/**
	 * 按章节ID集合删除章节
	 */
	public Integer deleteByChapterIds(List<String> chapterIds){
		if (chapterIds == null || chapterIds.isEmpty()){
			return 0;
		}
		return this.courseChapterMapper.deleteByChapterIds(chapterIds);
	}


}
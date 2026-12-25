package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 管理端数据看板视图对象
 * 汇总基础数据统计、课程 / 资源 / 考试概览、近 7 天学习活跃度、待办事项、
 * 最近课程动态与最新公告。
 */
public class DashboardVO {

    /**
     * 学生总数
     */
    private Integer studentCount;

    /**
     * 本月新增学生数
     */
    private Integer studentMonthAdd;

    /**
     * 教师总数
     */
    private Integer teacherCount;

    /**
     * 本月新增教师数
     */
    private Integer teacherMonthAdd;

    /**
     * 班级总数
     */
    private Integer classCount;

    /**
     * 课程总数
     */
    private Integer courseCount;

    /**
     * 必修课程数
     */
    private Integer requiredCourseCount;

    /**
     * 选修课程数
     */
    private Integer electiveCourseCount;

    /**
     * 本月新增课程数
     */
    private Integer courseMonthAdd;

    /**
     * 资源总数（上传成功的文件）
     */
    private Integer resourceCount;

    /**
     * 视频资源数
     */
    private Integer videoResourceCount;

    /**
     * 文档资源数
     */
    private Integer docResourceCount;

    /**
     * 考试总数
     */
    private Integer examCount;

    /**
     * 进行中的考试数
     */
    private Integer ongoingExamCount;

    /**
     * 今日学习人次
     */
    private Integer todayLearnCount;

    /**
     * 近 7 天每日学习人次（按日期升序，含无学习记录日期）
     */
    private List<DashboardDailyVO> weekLearnList;

    /**
     * 待批阅课后习题数
     */
    private Integer pendingHomeworkCount;

    /**
     * 待批阅考试答卷数
     */
    private Integer pendingExamSubmitCount;

    /**
     * 未发布的公告数
     */
    private Integer unpublishedNoticeCount;

    /**
     * 录制中的课程数
     */
    private Integer recordingCourseCount;

    /**
     * 最近课程动态（按更新时间倒序）
     */
    private List<DashboardCourseVO> recentCourses;

    /**
     * 最新公告（按创建时间倒序）
     */
    private List<DashboardNoticeVO> latestNotices;

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public Integer getStudentMonthAdd() {
        return studentMonthAdd;
    }

    public void setStudentMonthAdd(Integer studentMonthAdd) {
        this.studentMonthAdd = studentMonthAdd;
    }

    public Integer getTeacherCount() {
        return teacherCount;
    }

    public void setTeacherCount(Integer teacherCount) {
        this.teacherCount = teacherCount;
    }

    public Integer getTeacherMonthAdd() {
        return teacherMonthAdd;
    }

    public void setTeacherMonthAdd(Integer teacherMonthAdd) {
        this.teacherMonthAdd = teacherMonthAdd;
    }

    public Integer getClassCount() {
        return classCount;
    }

    public void setClassCount(Integer classCount) {
        this.classCount = classCount;
    }

    public Integer getCourseCount() {
        return courseCount;
    }

    public void setCourseCount(Integer courseCount) {
        this.courseCount = courseCount;
    }

    public Integer getRequiredCourseCount() {
        return requiredCourseCount;
    }

    public void setRequiredCourseCount(Integer requiredCourseCount) {
        this.requiredCourseCount = requiredCourseCount;
    }

    public Integer getElectiveCourseCount() {
        return electiveCourseCount;
    }

    public void setElectiveCourseCount(Integer electiveCourseCount) {
        this.electiveCourseCount = electiveCourseCount;
    }

    public Integer getCourseMonthAdd() {
        return courseMonthAdd;
    }

    public void setCourseMonthAdd(Integer courseMonthAdd) {
        this.courseMonthAdd = courseMonthAdd;
    }

    public Integer getResourceCount() {
        return resourceCount;
    }

    public void setResourceCount(Integer resourceCount) {
        this.resourceCount = resourceCount;
    }

    public Integer getVideoResourceCount() {
        return videoResourceCount;
    }

    public void setVideoResourceCount(Integer videoResourceCount) {
        this.videoResourceCount = videoResourceCount;
    }

    public Integer getDocResourceCount() {
        return docResourceCount;
    }

    public void setDocResourceCount(Integer docResourceCount) {
        this.docResourceCount = docResourceCount;
    }

    public Integer getExamCount() {
        return examCount;
    }

    public void setExamCount(Integer examCount) {
        this.examCount = examCount;
    }

    public Integer getOngoingExamCount() {
        return ongoingExamCount;
    }

    public void setOngoingExamCount(Integer ongoingExamCount) {
        this.ongoingExamCount = ongoingExamCount;
    }

    public Integer getTodayLearnCount() {
        return todayLearnCount;
    }

    public void setTodayLearnCount(Integer todayLearnCount) {
        this.todayLearnCount = todayLearnCount;
    }

    public List<DashboardDailyVO> getWeekLearnList() {
        return weekLearnList;
    }

    public void setWeekLearnList(List<DashboardDailyVO> weekLearnList) {
        this.weekLearnList = weekLearnList;
    }

    public Integer getPendingHomeworkCount() {
        return pendingHomeworkCount;
    }

    public void setPendingHomeworkCount(Integer pendingHomeworkCount) {
        this.pendingHomeworkCount = pendingHomeworkCount;
    }

    public Integer getPendingExamSubmitCount() {
        return pendingExamSubmitCount;
    }

    public void setPendingExamSubmitCount(Integer pendingExamSubmitCount) {
        this.pendingExamSubmitCount = pendingExamSubmitCount;
    }

    public Integer getUnpublishedNoticeCount() {
        return unpublishedNoticeCount;
    }

    public void setUnpublishedNoticeCount(Integer unpublishedNoticeCount) {
        this.unpublishedNoticeCount = unpublishedNoticeCount;
    }

    public Integer getRecordingCourseCount() {
        return recordingCourseCount;
    }

    public void setRecordingCourseCount(Integer recordingCourseCount) {
        this.recordingCourseCount = recordingCourseCount;
    }

    public List<DashboardCourseVO> getRecentCourses() {
        return recentCourses;
    }

    public void setRecentCourses(List<DashboardCourseVO> recentCourses) {
        this.recentCourses = recentCourses;
    }

    public List<DashboardNoticeVO> getLatestNotices() {
        return latestNotices;
    }

    public void setLatestNotices(List<DashboardNoticeVO> latestNotices) {
        this.latestNotices = latestNotices;
    }
}

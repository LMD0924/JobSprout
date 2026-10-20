package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.job.entity.JobApplyEntity;
import com.jobsprout.job.vo.CompanyApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/** 投递记录数据访问层，包含企业端简历查询与统计。 */
@Mapper
public interface JobApplyMapper extends BaseMapper<JobApplyEntity> {

    /** 检查是否已投递过同一职位。 */
    @Select("SELECT COUNT(1) FROM job_apply WHERE job_id = #{jobId} AND user_id = #{userId} AND deleted = 0")
    long countUserJobApply(@Param("jobId") Long jobId, @Param("userId") Long userId);

    /** 检查简历是否属于当前用户。 */
    @Select("SELECT COUNT(1) FROM resume WHERE id = #{resumeId} AND user_id = #{userId} AND deleted = 0")
    long countUserResume(@Param("resumeId") Long resumeId, @Param("userId") Long userId);

    /** 企业端分页查询收到的投递简历。 */
    @Select("<script>"
            + "SELECT ja.id, ja.job_id AS jobId, j.title AS jobTitle, ja.user_id AS userId, ja.resume_id AS resumeId, "
            + "ja.company_id AS companyId, ja.status, ja.remark, ja.apply_time AS applyTime, ja.update_time AS updateTime, "
            + "r.real_name AS realName, r.phone, r.email, r.education, r.school, r.major, r.skills, r.self_intro AS selfIntro, r.avatar, r.gender, r.birthday, r.graduation_year AS graduationYear, r.project_experience AS projectExperience, r.internship_experience AS internshipExperience "
            + "FROM job_apply ja "
            + "LEFT JOIN job j ON j.id = ja.job_id AND j.deleted = 0 "
            + "LEFT JOIN resume r ON r.id = ja.resume_id AND r.deleted = 0 "
            + "WHERE ja.company_id = #{companyId} AND ja.deleted = 0 "
            + "<if test='jobId != null'>AND ja.job_id = #{jobId} </if> "
            + "<if test='status != null'>AND ja.status = #{status} </if> "
            + "ORDER BY ja.apply_time DESC"
            + "</script>")
    Page<CompanyApplyVO> selectCompanyApplyPage(Page<CompanyApplyVO> page,
                                                 @Param("companyId") Long companyId,
                                                 @Param("jobId") Long jobId,
                                                 @Param("status") Integer status);

    /** 查询单条投递详情（含简历信息）。 */
    @Select("SELECT ja.id, ja.job_id AS jobId, j.title AS jobTitle, ja.user_id AS userId, ja.resume_id AS resumeId, "
            + "ja.company_id AS companyId, ja.status, ja.remark, ja.apply_time AS applyTime, ja.update_time AS updateTime, "
            + "r.real_name AS realName, r.phone, r.email, r.education, r.school, r.major, r.skills, r.self_intro AS selfIntro, r.avatar, r.gender, r.birthday, r.graduation_year AS graduationYear, r.project_experience AS projectExperience, r.internship_experience AS internshipExperience "
            + "FROM job_apply ja "
            + "LEFT JOIN job j ON j.id = ja.job_id AND j.deleted = 0 "
            + "LEFT JOIN resume r ON r.id = ja.resume_id AND r.deleted = 0 "
            + "WHERE ja.id = #{id} AND ja.deleted = 0")
    CompanyApplyVO selectApplyDetail(@Param("id") Long id);

    /** 更新投递状态与备注。 */
    @Update("UPDATE job_apply SET status = #{status}, remark = #{remark}, update_time = #{now} "
            + "WHERE id = #{id} AND deleted = 0")
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("remark") String remark,
                     @Param("now") LocalDateTime now);

    /** 企业投递总数。 */
    @Select("SELECT COUNT(1) FROM job_apply WHERE company_id = #{companyId} AND deleted = 0")
    long countByCompany(@Param("companyId") Long companyId);

    /** 企业待处理投递数。 */
    @Select("SELECT COUNT(1) FROM job_apply WHERE company_id = #{companyId} AND status = 0 AND deleted = 0")
    long countPendingByCompany(@Param("companyId") Long companyId);

    /** 企业今日投递数。 */
    @Select("SELECT COUNT(1) FROM job_apply WHERE company_id = #{companyId} AND deleted = 0 "
            + "AND DATE(apply_time) = DATE(#{now})")
    long countTodayByCompany(@Param("companyId") Long companyId, @Param("now") LocalDateTime now);

    /** 企业最近投递记录。 */
    @Select("SELECT ja.id, ja.job_id AS jobId, j.title AS jobTitle, ja.user_id AS userId, ja.resume_id AS resumeId, "
            + "ja.company_id AS companyId, ja.status, ja.remark, ja.apply_time AS applyTime, ja.update_time AS updateTime, "
            + "r.real_name AS realName, r.phone, r.email, r.education, r.school, r.major, r.skills, r.self_intro AS selfIntro, r.avatar, r.gender, r.birthday, r.graduation_year AS graduationYear, r.project_experience AS projectExperience, r.internship_experience AS internshipExperience "
            + "FROM job_apply ja "
            + "LEFT JOIN job j ON j.id = ja.job_id AND j.deleted = 0 "
            + "LEFT JOIN resume r ON r.id = ja.resume_id AND r.deleted = 0 "
            + "WHERE ja.company_id = #{companyId} AND ja.deleted = 0 "
            + "ORDER BY ja.apply_time DESC LIMIT #{limit}")
    List<CompanyApplyVO> selectRecentApplies(@Param("companyId") Long companyId,
                                             @Param("limit") int limit);
}

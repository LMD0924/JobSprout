package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.vo.JobVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 职位数据访问层，包含分页搜索与推荐查询。 */
@Mapper
public interface JobMapper extends BaseMapper<JobEntity> {

    /**
     * 分页搜索职位（仅返回上架且审核通过的职位），关联企业信息。
     *
     * @param page        分页参数
     * @param keyword     关键词（匹配标题或描述）
     * @param city        城市
     * @param salaryMin   薪资下限（K）
     * @param salaryMax   薪资上限（K）
     * @param experience  经验要求
     * @param tag         标签
     * @param sort        排序方式：latest / salary / hot
     */
    @Select("<script>"
            + "SELECT j.id, j.company_id AS companyId, j.title, j.description, j.responsibilities, j.requirements, "
            + "j.bonus, j.salary, j.salary_min AS salaryMin, j.salary_max AS salaryMax, j.location, j.city, "
            + "j.education, j.experience, j.type, j.nature, j.tags, j.hiring_count AS hiringCount, j.status, "
            + "j.audit_status AS auditStatus, j.audit_remark AS auditRemark, j.hot, j.color, j.publish_time AS publishTime, "
            + "j.create_time AS createTime, j.update_time AS updateTime, "
            + "ci.company_name AS companyName, ci.logo AS companyLogo, ci.industry, ci.size AS scale "
            + "FROM job j LEFT JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.deleted = 0 AND j.status = 1 AND j.audit_status = 1 AND ci.status = 1 AND ci.audit_status = 1 "
            + "<if test='keyword != null and keyword != \"\"'>"
            + "AND (j.title LIKE CONCAT('%', #{keyword}, '%') OR j.description LIKE CONCAT('%', #{keyword}, '%')) "
            + "</if> "
            + "<if test='city != null and city != \"\"'>AND j.city = #{city} </if> "
            + "<if test='salaryMin != null'>AND j.salary_max &gt;= #{salaryMin} </if> "
            + "<if test='salaryMax != null'>AND j.salary_min &lt;= #{salaryMax} </if> "
            + "<if test='experience != null and experience != \"\"'>AND j.experience = #{experience} </if> "
            + "<if test='tag != null and tag != \"\"'>AND FIND_IN_SET(#{tag}, j.tags) &gt; 0 </if> "
            + "ORDER BY "
            + "<choose>"
            + "<when test='sort == \"salary\"'>j.salary_max DESC</when>"
            + "<when test='sort == \"hot\"'>j.hot DESC, j.create_time DESC</when>"
            + "<otherwise>j.create_time DESC</otherwise>"
            + "</choose>"
            + "</script>")
    Page<JobVO> searchJobs(Page<JobVO> page,
                            @Param("keyword") String keyword,
                            @Param("city") String city,
                            @Param("salaryMin") Integer salaryMin,
                            @Param("salaryMax") Integer salaryMax,
                            @Param("experience") String experience,
                            @Param("tag") String tag,
                            @Param("sort") String sort);

    /** 查询职位详情，关联企业信息。 */
    @Select("SELECT j.id, j.company_id AS companyId, j.title, j.description, j.responsibilities, j.requirements, "
            + "j.bonus, j.salary, j.salary_min AS salaryMin, j.salary_max AS salaryMax, j.location, j.city, "
            + "j.education, j.experience, j.type, j.nature, j.tags, j.hiring_count AS hiringCount, j.status, "
            + "j.audit_status AS auditStatus, j.audit_remark AS auditRemark, j.hot, j.color, j.publish_time AS publishTime, "
            + "j.create_time AS createTime, j.update_time AS updateTime, "
            + "ci.company_name AS companyName, ci.logo AS companyLogo, ci.industry, ci.size AS scale "
            + "FROM job j LEFT JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.id = #{id} AND j.deleted = 0")
    JobVO selectJobDetail(@Param("id") Long id);

    /** 推荐职位：上架且审核通过，按热门、创建时间倒序取 5 条。 */
    @Select("SELECT j.id, j.company_id AS companyId, j.title, j.description, j.responsibilities, j.requirements, "
            + "j.bonus, j.salary, j.salary_min AS salaryMin, j.salary_max AS salaryMax, j.location, j.city, "
            + "j.education, j.experience, j.type, j.nature, j.tags, j.hiring_count AS hiringCount, j.status, "
            + "j.audit_status AS auditStatus, j.audit_remark AS auditRemark, j.hot, j.color, j.publish_time AS publishTime, "
            + "j.create_time AS createTime, j.update_time AS updateTime, "
            + "ci.company_name AS companyName, ci.logo AS companyLogo, ci.industry, ci.size AS scale "
            + "FROM job j LEFT JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.deleted = 0 AND j.status = 1 AND j.audit_status = 1 AND ci.status = 1 AND ci.audit_status = 1 "
            + "ORDER BY j.hot DESC, j.create_time DESC LIMIT 5")
    List<JobVO> recommendJobs();

    /** 根据职位 ID 查询所属企业的 user_id。 */
    @Select("SELECT ci.user_id FROM job j JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.id = #{jobId} AND j.deleted = 0")
    Long selectJobCompanyUserId(@Param("jobId") Long jobId);

    /** 根据职位 ID 查询 company_id。 */
    @Select("SELECT company_id FROM job WHERE id = #{jobId} AND deleted = 0")
    Long selectJobCompanyId(@Param("jobId") Long jobId);

    /** 企业端分页查询自己的职位。 */
    @Select("<script>"
            + "SELECT j.id, j.company_id AS companyId, j.title, j.description, j.responsibilities, j.requirements, "
            + "j.bonus, j.salary, j.salary_min AS salaryMin, j.salary_max AS salaryMax, j.location, j.city, "
            + "j.education, j.experience, j.type, j.nature, j.tags, j.hiring_count AS hiringCount, j.status, "
            + "j.audit_status AS auditStatus, j.audit_remark AS auditRemark, j.hot, j.color, j.publish_time AS publishTime, "
            + "j.create_time AS createTime, j.update_time AS updateTime, "
            + "ci.company_name AS companyName, ci.logo AS companyLogo, ci.industry, ci.size AS scale, "
            + "(SELECT COUNT(1) FROM job_apply a WHERE a.job_id = j.id AND a.deleted = 0) AS applyCount "
            + "FROM job j LEFT JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.deleted = 0 AND j.company_id = #{companyId} "
            + "<if test='status != null'>AND j.status = #{status} </if>"
            + "ORDER BY j.create_time DESC"
            + "</script>")
    Page<JobVO> selectCompanyJobs(Page<JobVO> page,
                                  @Param("companyId") Long companyId,
                                  @Param("status") Integer status);
}

package com.jobsprout.resume.mapper;

import com.jobsprout.resume.entity.JobInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 职位文本查询，仅提供人岗匹配与 Offer 补全所需的最小字段集。 */
@Mapper
public interface JobInfoMapper {

    String COLUMNS = "id, company_id AS companyId, title, description, responsibilities, requirements, tags, salary, hot ";

    @Select("SELECT " + COLUMNS + "FROM job WHERE id = #{jobId} AND deleted = 0")
    JobInfo selectJobById(@Param("jobId") Long jobId);

    /** 推荐职位候选集：已上架且审核通过，按热度与发布时间倒序。 */
    @Select("SELECT " + COLUMNS + "FROM job WHERE deleted = 0 AND status = 1 AND audit_status = 1 "
            + "ORDER BY hot DESC, publish_time DESC, id DESC LIMIT 50")
    List<JobInfo> selectRecommendJobs();
}

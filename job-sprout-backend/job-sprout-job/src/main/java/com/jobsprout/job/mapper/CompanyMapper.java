package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.job.entity.CompanyEntity;
import com.jobsprout.job.vo.InterviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/** 企业信息数据访问层。 */
@Mapper
public interface CompanyMapper extends BaseMapper<CompanyEntity> {

    /** 根据用户 ID 查询企业信息。 */
    @Select("SELECT * FROM company_info WHERE user_id = #{userId} AND deleted = 0 LIMIT 1")
    CompanyEntity selectByUserId(@Param("userId") Long userId);

    /** 企业即将到来的面试安排。 */
    @Select("SELECT i.id, i.job_id AS jobId, j.title AS jobTitle, i.company_id AS companyId, "
            + "i.student_user_id AS studentUserId, i.apply_id AS applyId, "
            + "i.interview_time AS interviewTime, i.location, i.type, i.status, i.remark, "
            + "r.real_name AS studentName "
            + "FROM interview i "
            + "LEFT JOIN job j ON j.id = i.job_id AND j.deleted = 0 "
            + "LEFT JOIN company_info ci ON ci.id = i.company_id AND ci.deleted = 0 "
            + "LEFT JOIN job_apply ja ON ja.id = i.apply_id AND ja.deleted = 0 "
            + "LEFT JOIN resume r ON r.id = ja.resume_id AND r.deleted = 0 "
            + "WHERE i.company_id = #{companyId} AND i.deleted = 0 "
            + "AND i.interview_time >= #{from} "
            + "ORDER BY i.interview_time ASC LIMIT 10")
    List<InterviewVO> selectUpcomingInterviews(@Param("companyId") Long companyId,
                                                 @Param("from") LocalDateTime from);
}

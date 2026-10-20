package com.jobsprout.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.interview.entity.Interview;
import com.jobsprout.interview.vo.InterviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 面试数据访问层，关联职位、企业与学生信息。 */
@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {

    @Select("SELECT company_id FROM job WHERE id = #{jobId} AND deleted = 0")
    Long selectJobCompanyId(@Param("jobId") Long jobId);

    @Select("SELECT ci.user_id FROM job j JOIN company_info ci ON ci.id = j.company_id AND ci.deleted = 0 "
            + "WHERE j.id = #{jobId} AND j.deleted = 0")
    Long selectJobCompanyUserId(@Param("jobId") Long jobId);

    @Select("SELECT ci.user_id FROM interview i JOIN company_info ci ON ci.id = i.company_id AND ci.deleted = 0 "
            + "WHERE i.id = #{id} AND i.deleted = 0")
    Long selectInterviewCompanyUserId(@Param("id") Long id);

    @Select("SELECT i.id, i.job_id AS jobId, i.company_id AS companyId, i.student_user_id AS studentUserId, "
            + "i.apply_id AS applyId, i.interview_time AS interviewTime, i.location, i.type, i.status, "
            + "i.remark, i.create_time AS createTime, i.update_time AS updateTime, "
            + "j.title AS jobTitle, ci.company_name AS companyName, "
            + "su.nickname AS studentName, su.avatar AS studentAvatar, i.rating, i.eval_result AS evalResult, i.strengths, i.weaknesses, i.suggestion, i.eval_time AS evalTime, r.phone, r.email, r.education, r.school "
            + "FROM interview i LEFT JOIN job j ON j.id = i.job_id AND j.deleted = 0 "
            + "LEFT JOIN company_info ci ON ci.id = i.company_id AND ci.deleted = 0 "
            + "LEFT JOIN sys_user su ON su.id = i.student_user_id AND su.deleted = 0 LEFT JOIN resume r ON r.user_id = i.student_user_id AND r.deleted = 0 "
            + "WHERE i.student_user_id = #{studentUserId} AND i.deleted = 0 ORDER BY i.interview_time DESC")
    Page<InterviewVO> selectStudentPage(Page<InterviewVO> page, @Param("studentUserId") Long studentUserId);

    @Select("SELECT i.id, i.job_id AS jobId, i.company_id AS companyId, i.student_user_id AS studentUserId, "
            + "i.apply_id AS applyId, i.interview_time AS interviewTime, i.location, i.type, i.status, "
            + "i.remark, i.create_time AS createTime, i.update_time AS updateTime, "
            + "j.title AS jobTitle, ci.company_name AS companyName, "
            + "su.nickname AS studentName, su.avatar AS studentAvatar, i.rating, i.eval_result AS evalResult, i.strengths, i.weaknesses, i.suggestion, i.eval_time AS evalTime, r.phone, r.email, r.education, r.school "
            + "FROM interview i LEFT JOIN job j ON j.id = i.job_id AND j.deleted = 0 "
            + "LEFT JOIN company_info ci ON ci.id = i.company_id AND ci.deleted = 0 "
            + "LEFT JOIN sys_user su ON su.id = i.student_user_id AND su.deleted = 0 LEFT JOIN resume r ON r.user_id = i.student_user_id AND r.deleted = 0 "
            + "WHERE ci.user_id = #{companyUserId} AND i.deleted = 0 ORDER BY i.interview_time DESC")
    Page<InterviewVO> selectCompanyPage(Page<InterviewVO> page, @Param("companyUserId") Long companyUserId);

    @Select("SELECT i.id, i.job_id AS jobId, i.company_id AS companyId, i.student_user_id AS studentUserId, "
            + "i.apply_id AS applyId, i.interview_time AS interviewTime, i.location, i.type, i.status, "
            + "i.remark, i.create_time AS createTime, i.update_time AS updateTime, "
            + "j.title AS jobTitle, ci.company_name AS companyName, "
            + "su.nickname AS studentName, su.avatar AS studentAvatar, i.rating, i.eval_result AS evalResult, i.strengths, i.weaknesses, i.suggestion, i.eval_time AS evalTime, r.phone, r.email, r.education, r.school "
            + "FROM interview i LEFT JOIN job j ON j.id = i.job_id AND j.deleted = 0 "
            + "LEFT JOIN company_info ci ON ci.id = i.company_id AND ci.deleted = 0 "
            + "LEFT JOIN sys_user su ON su.id = i.student_user_id AND su.deleted = 0 LEFT JOIN resume r ON r.user_id = i.student_user_id AND r.deleted = 0 "
            + "WHERE i.id = #{id} AND i.deleted = 0")
    InterviewVO selectDetailById(@Param("id") Long id);

    @Update("UPDATE job_apply SET status = #{status}, update_time = NOW() WHERE id = #{applyId} AND deleted = 0")
    int updateApplyStatus(@Param("applyId") Long applyId, @Param("status") Integer status);
}

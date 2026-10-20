package com.jobsprout.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.interview.entity.InterviewExperience;
import com.jobsprout.interview.vo.InterviewExperienceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 面经数据访问层，关联作者信息并支持关键词检索。 */
@Mapper
public interface ExperienceMapper extends BaseMapper<InterviewExperience> {

    @Select("SELECT ie.id, ie.user_id AS userId, ie.company_name AS companyName, ie.job_title AS jobTitle, "
            + "ie.experience_content AS experienceContent, ie.rating, ie.tags, "
            + "ie.create_time AS createTime, ie.update_time AS updateTime, "
            + "su.nickname AS authorName, su.avatar AS authorAvatar "
            + "FROM interview_experience ie LEFT JOIN sys_user su ON su.id = ie.user_id AND su.deleted = 0 "
            + "WHERE ie.deleted = 0 "
            + "AND ie.audit_status = 1 "
            + "AND (#{search} IS NULL OR #{search} = '' "
            + "OR ie.company_name LIKE CONCAT('%', #{search}, '%') "
            + "OR ie.job_title LIKE CONCAT('%', #{search}, '%')) "
            + "ORDER BY ie.create_time DESC")
    Page<InterviewExperienceVO> selectExperiencePage(Page<InterviewExperienceVO> page,
                                                     @Param("search") String search);
}

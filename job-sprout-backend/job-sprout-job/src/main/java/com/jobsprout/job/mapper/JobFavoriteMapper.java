package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.job.entity.JobFavoriteEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 职位收藏数据访问层。 */
@Mapper
public interface JobFavoriteMapper extends BaseMapper<JobFavoriteEntity> {

    /** 判断用户是否已收藏某职位。 */
    @Select("SELECT COUNT(1) FROM job_favorite WHERE user_id = #{userId} AND job_id = #{jobId} AND deleted = 0")
    long countFavorite(@Param("userId") Long userId, @Param("jobId") Long jobId);
}

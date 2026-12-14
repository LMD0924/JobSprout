package com.jobsprout.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.interview.entity.ExperienceLike;
import org.apache.ibatis.annotations.Mapper;

/** 面经点赞数据访问层。 */
@Mapper
public interface ExperienceLikeMapper extends BaseMapper<ExperienceLike> {
}

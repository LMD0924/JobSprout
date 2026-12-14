package com.jobsprout.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.resume.entity.UserSkill;
import org.apache.ibatis.annotations.Mapper;

/** 用户技能标签数据访问层。 */
@Mapper
public interface UserSkillMapper extends BaseMapper<UserSkill> {
}

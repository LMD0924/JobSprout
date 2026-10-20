package com.jobsprout.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.user.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * sys_user 数据访问层。
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}

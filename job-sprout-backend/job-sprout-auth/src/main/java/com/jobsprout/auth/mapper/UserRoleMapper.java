package com.jobsprout.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.auth.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

/** user_role 数据访问层。 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}

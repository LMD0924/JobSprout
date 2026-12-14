package com.jobsprout.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.auth.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/** role 数据访问层。 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}

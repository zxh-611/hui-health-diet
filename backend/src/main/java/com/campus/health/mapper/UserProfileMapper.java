package com.campus.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.health.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * UserProfile 数据访问层，继承 MyBatis-Plus 通用 CRUD
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}

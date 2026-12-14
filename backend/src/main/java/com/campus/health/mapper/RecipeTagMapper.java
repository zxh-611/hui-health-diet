package com.campus.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.health.entity.RecipeTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * RecipeTag 数据访问层，继承 MyBatis-Plus 通用 CRUD
 */
@Mapper
public interface RecipeTagMapper extends BaseMapper<RecipeTag> {
}

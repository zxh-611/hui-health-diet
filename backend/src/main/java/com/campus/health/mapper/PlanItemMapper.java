package com.campus.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.health.entity.PlanItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * PlanItem 数据访问层，继承 MyBatis-Plus 通用 CRUD
 */
@Mapper
public interface PlanItemMapper extends BaseMapper<PlanItem> {
}

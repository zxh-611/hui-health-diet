package com.campus.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.health.entity.BodyMetric;
import org.apache.ibatis.annotations.Mapper;

/**
 * BodyMetric 数据访问层，继承 MyBatis-Plus 通用 CRUD
 */
@Mapper
public interface BodyMetricMapper extends BaseMapper<BodyMetric> {
}

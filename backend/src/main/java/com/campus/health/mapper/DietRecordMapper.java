package com.campus.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.health.entity.DietRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DietRecord 数据访问层，附带按天汇总的统计查询
 */
@Mapper
public interface DietRecordMapper extends BaseMapper<DietRecord> {

    /**
     * 统计某用户指定日期区间内每天的摄入总量
     */
    @Select("SELECT record_date AS recordDate, IFNULL(SUM(calorie),0) AS calorie, " +
            "IFNULL(SUM(protein),0) AS protein, IFNULL(SUM(fat),0) AS fat, IFNULL(SUM(carb),0) AS carb " +
            "FROM diet_record WHERE user_id = #{userId} AND record_date BETWEEN #{start} AND #{end} " +
            "GROUP BY record_date ORDER BY record_date")
    List<Map<String, Object>> sumByDay(@Param("userId") Long userId,
                                       @Param("start") LocalDate start,
                                       @Param("end") LocalDate end);
}

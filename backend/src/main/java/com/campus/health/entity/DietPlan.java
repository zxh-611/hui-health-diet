package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 饮食计划：一次生成覆盖若干天，用户 1:N
 */
@Data
@TableName("diet_plan")
public class DietPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String planName;
    private java.time.LocalDate startDate;
    private java.time.LocalDate endDate;
    private Integer targetCalorie;
    private String status;
    private java.time.LocalDateTime createTime;
}

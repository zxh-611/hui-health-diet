package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 体重体脂记录：用户 1:N，用于趋势图
 */
@Data
@TableName("body_metric")
public class BodyMetric {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private java.time.LocalDate recordDate;
    private Double weight;
    private Double bodyFat;
    private Double bmi;
    private java.time.LocalDateTime createTime;
}

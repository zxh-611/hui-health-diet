package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 食材：营养成分按每 100g 记
 */
@Data
@TableName("ingredient")
public class Ingredient {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String category;
    private Double calorie;
    private Double protein;
    private Double fat;
    private Double carb;
    private Double sodium;
    private String unit;
    private java.time.LocalDateTime createTime;
}

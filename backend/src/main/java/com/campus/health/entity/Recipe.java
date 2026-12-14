package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 食谱：营养值按“一份”记，由食材用量汇总而来
 */
@Data
@TableName("recipe")
public class Recipe {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String mealType;
    private String description;
    private String steps;
    private String suitable;
    private Double totalCalorie;
    private Double protein;
    private Double fat;
    private Double carb;
    private Integer cookTime;
    private java.time.LocalDateTime createTime;
}

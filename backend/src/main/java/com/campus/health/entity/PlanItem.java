package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 计划明细：计划 1:N，每条对应某天某一餐的食谱
 */
@Data
@TableName("plan_item")
public class PlanItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private java.time.LocalDate planDate;
    private String mealType;
    private Long recipeId;
    private Double calorie;
    private Integer done;
}

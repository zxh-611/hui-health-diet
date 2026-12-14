package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 饮食记录：用户 1:N，记录实际吃了什么
 */
@Data
@TableName("diet_record")
public class DietRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private java.time.LocalDate recordDate;
    private String mealType;
    private Long recipeId;
    private String foodName;
    private Double amount;
    private Double calorie;
    private Double protein;
    private Double fat;
    private Double carb;
    private String remark;
    private java.time.LocalDateTime createTime;
}

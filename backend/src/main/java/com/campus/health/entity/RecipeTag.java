package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 食谱-标签关联表（多对多中间表）
 */
@Data
@TableName("recipe_tag")
public class RecipeTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recipeId;
    private Long tagId;
}

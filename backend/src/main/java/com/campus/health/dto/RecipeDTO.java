package com.campus.health.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 食谱提交对象：主表字段 + 食材清单（多对多）+ 标签
 */
@Data
public class RecipeDTO {
    private Long id;
    @NotBlank(message = "食谱名称不能为空")
    private String name;
    @NotBlank(message = "餐次不能为空")
    private String mealType;
    private String description;
    private String steps;
    private String suitable;
    private Integer cookTime;
    private List<Long> tagIds;
    private List<Item> ingredients;

    @Data
    public static class Item {
        private Long ingredientId;
        private Double amount;
    }
}

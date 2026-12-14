package com.campus.health.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RecordDTO {
    private Long id;
    @NotNull(message = "记录日期不能为空")
    private LocalDate recordDate;
    @NotNull(message = "餐次不能为空")
    private String mealType;
    private Long recipeId;
    private String foodName;
    private Double amount;
    private Double calorie;
    private String remark;
}

package com.campus.health.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 健康档案提交对象
 */
@Data
public class ProfileDTO {
    @NotNull(message = "性别不能为空")
    private String gender;
    @NotNull(message = "年龄不能为空")
    private Integer age;
    @NotNull(message = "身高不能为空")
    private Double height;
    @NotNull(message = "体重不能为空")
    private Double weight;
    private String activityLevel;
    private String goal;
    private String allergy;
    private String disease;
}

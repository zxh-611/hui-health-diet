package com.campus.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 健康档案：与用户 1:1，系统据此计算个性化热量与营养目标
 */
@Data
@TableName("user_profile")
public class UserProfile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String gender;
    private Integer age;
    private Double height;
    private Double weight;
    private String activityLevel;
    private String goal;
    private String allergy;
    private String disease;
    private Double bmi;
    private Integer targetCalorie;
    private Double targetProtein;
    private Double targetFat;
    private Double targetCarb;
    private java.time.LocalDateTime createTime;
    private java.time.LocalDateTime updateTime;
}

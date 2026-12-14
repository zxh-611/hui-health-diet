package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.health.dto.ProfileDTO;
import com.campus.health.entity.BodyMetric;
import com.campus.health.entity.UserProfile;
import com.campus.health.mapper.BodyMetricMapper;
import com.campus.health.mapper.UserProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康档案服务：保存档案并计算 BMI、基础代谢、每日目标热量与三大营养素目标
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileMapper profileMapper;
    private final BodyMetricMapper bodyMetricMapper;

    public UserProfile getByUserId(Long userId) {
        UserProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<UserProfile>()
                .eq(UserProfile::getUserId, userId));
        if (profile == null) {
            profile = new UserProfile();
            profile.setUserId(userId);
            profile.setGender("MALE");
            profile.setActivityLevel("LIGHT");
            profile.setGoal("KEEP");
            profile.setCreateTime(LocalDateTime.now());
            profile.setUpdateTime(LocalDateTime.now());
            profileMapper.insert(profile);
        }
        return profile;
    }

    public UserProfile save(Long userId, ProfileDTO dto) {
        UserProfile profile = getByUserId(userId);
        profile.setGender(dto.getGender());
        profile.setAge(dto.getAge());
        profile.setHeight(dto.getHeight());
        profile.setWeight(dto.getWeight());
        profile.setActivityLevel(dto.getActivityLevel() == null ? "LIGHT" : dto.getActivityLevel());
        profile.setGoal(dto.getGoal() == null ? "KEEP" : dto.getGoal());
        profile.setAllergy(dto.getAllergy());
        profile.setDisease(dto.getDisease());
        calculate(profile);
        profile.setUpdateTime(LocalDateTime.now());
        profileMapper.updateById(profile);

        // 体重变化同步写入体测记录，供趋势图使用
        BodyMetric metric = new BodyMetric();
        metric.setUserId(userId);
        metric.setRecordDate(LocalDate.now());
        metric.setWeight(profile.getWeight());
        metric.setBmi(profile.getBmi());
        metric.setCreateTime(LocalDateTime.now());
        bodyMetricMapper.insert(metric);
        return profile;
    }

    /**
     * 计算逻辑：Mifflin-St Jeor 公式算基础代谢，乘活动系数，再按目标增减 400 kcal
     */
    private void calculate(UserProfile p) {
        double h = p.getHeight() == null ? 170 : p.getHeight();
        double w = p.getWeight() == null ? 60 : p.getWeight();
        int age = p.getAge() == null ? 20 : p.getAge();
        double bmr = 10 * w + 6.25 * h - 5 * age + ("FEMALE".equals(p.getGender()) ? -161 : 5);
        double factor = switch (p.getActivityLevel()) {
            case "SEDENTARY" -> 1.2;
            case "MODERATE" -> 1.55;
            case "ACTIVE" -> 1.725;
            default -> 1.375;
        };
        double delta = switch (p.getGoal()) {
            case "LOSE" -> -400;
            case "GAIN" -> 300;
            default -> 0;
        };
        int target = (int) Math.round(bmr * factor + delta);
        p.setTargetCalorie(target);
        p.setTargetProtein(Math.round(target * 0.25 / 4 * 10) / 10.0);
        p.setTargetFat(Math.round(target * 0.25 / 9 * 10) / 10.0);
        p.setTargetCarb(Math.round(target * 0.50 / 4 * 10) / 10.0);
        p.setBmi(Math.round(w / Math.pow(h / 100, 2) * 10) / 10.0);
    }

    public List<BodyMetric> weightTrend(Long userId) {
        return bodyMetricMapper.selectList(new LambdaQueryWrapper<BodyMetric>()
                .eq(BodyMetric::getUserId, userId)
                .orderByAsc(BodyMetric::getRecordDate));
    }
}

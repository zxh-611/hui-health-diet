package com.campus.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.health.common.Result;
import com.campus.health.entity.DietPlan;
import com.campus.health.entity.UserProfile;
import com.campus.health.mapper.DietPlanMapper;
import com.campus.health.mapper.DietRecordMapper;
import com.campus.health.mapper.UserProfileMapper;
import com.campus.health.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计接口：首页看板数据（今日摄入、目标完成度、近七天趋势）
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final DietRecordMapper recordMapper;
    private final UserProfileMapper profileMapper;
    private final DietPlanMapper planMapper;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Long userId = UserContext.userId();
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> week = recordMapper.sumByDay(userId, today.minusDays(6), today);

        Map<String, Object> todayData = new LinkedHashMap<>();
        todayData.put("calorie", 0.0);
        todayData.put("protein", 0.0);
        todayData.put("fat", 0.0);
        todayData.put("carb", 0.0);
        for (Map<String, Object> row : week) {
            if (today.toString().equals(String.valueOf(row.get("recordDate")))) {
                todayData = row;
            }
        }

        UserProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<UserProfile>()
                .eq(UserProfile::getUserId, userId));
        Long planCount = planMapper.selectCount(new LambdaQueryWrapper<DietPlan>()
                .eq(DietPlan::getUserId, userId));

        // 补齐没有记录的日期，保证前端折线图连续
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", d.toString());
            double calorie = 0;
            for (Map<String, Object> row : week) {
                if (d.toString().equals(String.valueOf(row.get("recordDate")))) {
                    calorie = Double.parseDouble(String.valueOf(row.get("calorie")));
                }
            }
            point.put("calorie", calorie);
            trend.add(point);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("today", todayData);
        result.put("target", profile == null ? 2000 : profile.getTargetCalorie());
        result.put("bmi", profile == null ? null : profile.getBmi());
        result.put("planCount", planCount);
        result.put("trend", trend);
        return Result.ok(result);
    }
}

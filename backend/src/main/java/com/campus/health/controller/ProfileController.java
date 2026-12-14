package com.campus.health.controller;

import com.campus.health.common.Result;
import com.campus.health.dto.ProfileDTO;
import com.campus.health.entity.BodyMetric;
import com.campus.health.entity.UserProfile;
import com.campus.health.security.UserContext;
import com.campus.health.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康档案接口
 */
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public Result<UserProfile> get() {
        return Result.ok(profileService.getByUserId(UserContext.userId()));
    }

    @PutMapping
    public Result<UserProfile> save(@Valid @RequestBody ProfileDTO dto) {
        return Result.ok(profileService.save(UserContext.userId(), dto));
    }

    @GetMapping("/weight-trend")
    public Result<List<BodyMetric>> weightTrend() {
        return Result.ok(profileService.weightTrend(UserContext.userId()));
    }
}

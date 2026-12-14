package com.campus.health.controller;

import com.campus.health.common.Result;
import com.campus.health.dto.PlanGenerateDTO;
import com.campus.health.security.UserContext;
import com.campus.health.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 饮食计划接口：一键生成、查看、完成打卡、删除
 */
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @PostMapping("/generate")
    public Result<Long> generate(@RequestBody PlanGenerateDTO dto) {
        return Result.ok(planService.generate(UserContext.userId(), dto));
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(planService.list(UserContext.userId()));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(planService.detail(UserContext.userId(), id));
    }

    @PutMapping("/items/{id}/done")
    public Result<Void> toggle(@PathVariable Long id) {
        planService.toggleDone(UserContext.userId(), id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        planService.delete(UserContext.userId(), id);
        return Result.ok();
    }
}

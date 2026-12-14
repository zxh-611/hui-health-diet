package com.campus.health.controller;

import com.campus.health.common.PageResult;
import com.campus.health.common.Result;
import com.campus.health.entity.SysUser;
import com.campus.health.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员接口：用户列表、启停用、重置密码、调整角色
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public Result<PageResult<SysUser>> users(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String keyword) {
        return Result.ok(userService.page(current, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @PutMapping("/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.resetPassword(id, body.get("password"));
        return Result.ok();
    }

    @PutMapping("/users/{id}/role")
    public Result<Void> role(@PathVariable Long id, @RequestBody Map<String, String> body) {
        userService.updateRole(id, body.get("role"));
        return Result.ok();
    }
}

package com.campus.health.controller;

import com.campus.health.common.Result;
import com.campus.health.dto.LoginDTO;
import com.campus.health.dto.LoginVO;
import com.campus.health.dto.RegisterDTO;
import com.campus.health.security.UserContext;
import com.campus.health.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口：注册、登录、当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @GetMapping("/me")
    public Result<Object> me() {
        return Result.ok(userService.getById(UserContext.userId()));
    }
}

package com.campus.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.health.common.BizException;
import com.campus.health.common.PageResult;
import com.campus.health.dto.LoginDTO;
import com.campus.health.dto.LoginVO;
import com.campus.health.dto.RegisterDTO;
import com.campus.health.entity.SysUser;
import com.campus.health.entity.UserProfile;
import com.campus.health.mapper.SysUserMapper;
import com.campus.health.mapper.UserProfileMapper;
import com.campus.health.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户服务：注册、登录、后台用户管理
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final UserProfileMapper profileMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);

        // 注册时同步建一条空白档案，保证 1:1 关系始终成立
        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setActivityLevel("LIGHT");
        profile.setGoal("KEEP");
        profile.setCreateTime(LocalDateTime.now());
        profile.setUpdateTime(LocalDateTime.now());
        profileMapper.insert(profile);
    }

    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    public SysUser getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public PageResult<SysUser> page(long current, long size, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword);
        }
        wrapper.orderByDesc(SysUser::getId);
        Page<SysUser> page = userMapper.selectPage(new Page<>(current, size), wrapper);
        page.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(page);
    }

    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public void resetPassword(Long id, String password) {
        if (!StringUtils.hasText(password) || password.length() < 6) {
            throw new BizException("新密码至少 6 位");
        }
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(encoder.encode(password));
        userMapper.updateById(user);
    }

    public void updateRole(Long id, String role) {
        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            throw new BizException("角色只能是 ADMIN 或 USER");
        }
        SysUser user = new SysUser();
        user.setId(id);
        user.setRole(role);
        userMapper.updateById(user);
    }
}

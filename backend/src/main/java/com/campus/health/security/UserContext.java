package com.campus.health.security;

/**
 * 当前请求的登录用户（ThreadLocal 保存，请求结束清理）
 */
public class UserContext {
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long userId() {
        LoginUser u = HOLDER.get();
        if (u == null) {
            throw new com.campus.health.common.BizException(401, "未登录或登录已过期");
        }
        return u.getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}

package com.campus.pet.common;

/**
 * 当前登录用户上下文，由 JwtInterceptor 写入，请求结束时清理。
 */
public final class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static Long userId() {
        CurrentUser user = HOLDER.get();
        return user == null ? null : user.userId();
    }

    public static String role() {
        CurrentUser user = HOLDER.get();
        return user == null ? null : user.role();
    }

    public static Long requireUserId() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "请先登录");
        }
        return user.userId();
    }

    public record CurrentUser(Long userId, String username, String role) {
    }
}

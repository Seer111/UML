package cn.scuec.icpc.security;

import cn.scuec.icpc.common.BusinessException;

public final class UserContext {
    private static final ThreadLocal<SessionUser> HOLDER = new ThreadLocal<>();

    private UserContext() {}

    public static void set(SessionUser user) { HOLDER.set(user); }

    public static SessionUser get() { return HOLDER.get(); }

    public static void clear() { HOLDER.remove(); }

    public static SessionUser require() {
        SessionUser user = HOLDER.get();
        if (user == null) throw new BusinessException(401, "登录已失效，请重新登录");
        return user;
    }

    public static String getUsername() {
        SessionUser user = HOLDER.get();
        return user == null ? null : user.getUsername();
    }

    public static Role role() {
        SessionUser user = HOLDER.get();
        return user == null ? null : user.getRole();
    }

    public static boolean isManager() {
        Role role = role();
        return role != null && role.isManager();
    }
}

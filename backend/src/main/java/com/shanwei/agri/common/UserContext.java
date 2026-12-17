package com.shanwei.agri.common;

import com.shanwei.agri.entity.User;

public class UserContext {
    private static final ThreadLocal<User> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(User user) {
        HOLDER.set(user);
    }

    public static User get() {
        return HOLDER.get();
    }

    public static User require() {
        User user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "请先登录");
        }
        return user;
    }

    public static Long userId() {
        return require().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}

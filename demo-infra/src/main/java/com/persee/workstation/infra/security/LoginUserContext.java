package com.persee.workstation.infra.security;

public final class LoginUserContext {

    private static final ThreadLocal<LoginUser> CURRENT = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(LoginUser user) {
        CURRENT.set(user);
    }

    public static LoginUser get() {
        return CURRENT.get();
    }

    public static boolean isLogin() {
        return CURRENT.get() != null;
    }

    public static void clear() {
        CURRENT.remove();
    }
}

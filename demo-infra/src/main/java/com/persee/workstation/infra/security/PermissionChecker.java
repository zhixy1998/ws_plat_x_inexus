package com.persee.workstation.infra.security;

public interface PermissionChecker {

    boolean hasPermission(LoginUser user, String permission);
}

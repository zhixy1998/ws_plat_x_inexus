package com.persee.workstation.infra.security;

import java.util.Set;

public class DefaultPermissionChecker implements PermissionChecker {

    @Override
    public boolean hasPermission(LoginUser user, String required) {
        if (user == null || user.getPermissions() == null || required == null || required.isBlank()) {
            return false;
        }
        for (String granted : user.getPermissions()) {
            if (matches(granted, required)) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(String granted, String required) {
        if (granted == null || granted.isBlank()) {
            return false;
        }
        if ("*".equals(granted) || "*:*".equals(granted)) {
            return true;
        }
        if (granted.equalsIgnoreCase(required)) {
            return true;
        }
        if (granted.endsWith(":*")) {
            String prefix = granted.substring(0, granted.length() - 1);
            return required.toLowerCase().startsWith(prefix.toLowerCase());
        }
        return false;
    }
}

package com.persee.workstation.infra.security;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.util.Arrays;

@Aspect
public class PermissionAspect {

    private final PermissionChecker checker;

    public PermissionAspect(PermissionChecker checker) {
        this.checker = checker;
    }

    @Around("@annotation(requirePermission)")
    public Object aroundMethod(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        return check(joinPoint, requirePermission);
    }

    @Around("@within(requirePermission)")
    public Object aroundClass(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        // 方法上有注解时跳过，避免与方法级 advice 重复校验
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        if (signature.getMethod().isAnnotationPresent(RequirePermission.class)) {
            return joinPoint.proceed();
        }
        return check(joinPoint, requirePermission);
    }

    private Object check(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        LoginUser user = LoginUserContext.get();
        if (user == null) {
            throw new AccessDeniedException("未登录或无法识别当前用户");
        }
        boolean pass = requirePermission.mode() == RequirePermission.Mode.ALL
                ? Arrays.stream(requirePermission.value()).allMatch(p -> checker.hasPermission(user, p))
                : Arrays.stream(requirePermission.value()).anyMatch(p -> checker.hasPermission(user, p));
        if (!pass) {
            throw new AccessDeniedException("没有权限执行该操作");
        }
        return joinPoint.proceed();
    }
}


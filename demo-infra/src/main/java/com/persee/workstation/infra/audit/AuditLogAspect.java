package com.persee.workstation.infra.audit;

import com.persee.workstation.common.utils.IpUtils;
import com.persee.workstation.infra.log.TraceIdFilter;
import com.persee.workstation.infra.security.LoginUser;
import com.persee.workstation.infra.security.LoginUserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
public class AuditLogAspect {

    private final AuditEventPublisher publisher;

    public AuditLogAspect(AuditEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Around("@annotation(com.persee.workstation.infra.audit.AuditLog) || @within(com.persee.workstation.infra.audit.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuditLog audit = method.getAnnotation(AuditLog.class);
        if (audit == null) {
            audit = method.getDeclaringClass().getAnnotation(AuditLog.class);
        }
        if (audit == null) {
            return joinPoint.proceed();
        }

        long start = System.currentTimeMillis();
        boolean success = false;
        String error = null;
        try {
            Object result = joinPoint.proceed();
            success = true;
            return result;
        } catch (Throwable ex) {
            error = ex.getMessage();
            throw ex;
        } finally {
            try {
                publisher.publish(buildEvent(joinPoint, audit, start, success, error));
            } catch (Exception e) {
                log.warn("发布审计事件失败: {}", e.getMessage());
            }
        }
    }

    private AuditEvent buildEvent(ProceedingJoinPoint joinPoint, AuditLog audit, long start,
                                  boolean success, String error) {
        LoginUser user = LoginUserContext.get();
        HttpServletRequest request = currentRequest();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();

        return AuditEvent.builder()
                .timestamp(LocalDateTime.now())
                .traceId(MDC.get(TraceIdFilter.TRACE_ID))
                .operator(user == null ? "anonymous" : user.getUserName())
                .module(audit.module())
                .operation(audit.value().isEmpty() ? signature.getMethod().getName() : audit.value())
                .method(signature.getDeclaringType().getName() + "." + signature.getMethod().getName())
                .args(audit.includeArgs() ? maskArgs(joinPoint.getArgs()) : null)
                .ip(request == null ? null : IpUtils.getIpAddress(request))
                .durationMs(System.currentTimeMillis() - start)
                .success(success)
                .error(error)
                .build();
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String maskArgs(Object[] args) {
        return Arrays.stream(args)
                .map(this::maskArg)
                .limit(20)
                .collect(Collectors.joining(", "));
    }

    private String maskArg(Object arg) {
        if (arg == null) {
            return "null";
        }
        String text = String.valueOf(arg);
        String className = arg.getClass().getSimpleName().toLowerCase();
        if (className.contains("password") || className.contains("token") || className.contains("secret")) {
            return "***";
        }
        return text.length() > 200 ? text.substring(0, 200) + "..." : text;
    }
}

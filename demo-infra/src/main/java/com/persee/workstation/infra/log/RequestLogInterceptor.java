package com.persee.workstation.infra.log;

import com.persee.workstation.common.utils.IpUtils;
import com.persee.workstation.infra.security.LoginUserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final String START_TIME = "infraStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME, System.currentTimeMillis());
        log.info("请求开始 traceId={} ip={} {} {}",
                MDC.get(TraceIdFilter.TRACE_ID), IpUtils.getIpAddress(request),
                request.getMethod(), request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                @Nullable Exception ex) {
        Long start = (Long) request.getAttribute(START_TIME);
        long cost = start == null ? 0 : System.currentTimeMillis() - start;
        if (ex != null) {
            log.warn("请求异常 traceId={} {} {} 耗时={}ms error={}",
                    MDC.get(TraceIdFilter.TRACE_ID), request.getMethod(), request.getRequestURI(),
                    cost, ex.getMessage());
        } else {
            log.info("请求完成 traceId={} {} {} 耗时={}ms",
                    MDC.get(TraceIdFilter.TRACE_ID), request.getMethod(), request.getRequestURI(), cost);
        }
        LoginUserContext.clear();
    }
}

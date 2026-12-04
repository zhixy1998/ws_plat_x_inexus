package com.persee.workstation.infra.config;

import com.persee.workstation.infra.security.DefaultPermissionChecker;
import com.persee.workstation.infra.security.JwtAuthenticationFilter;
import com.persee.workstation.infra.security.JwtProperties;
import com.persee.workstation.infra.security.JwtTokenService;
import com.persee.workstation.infra.security.PermissionAspect;
import com.persee.workstation.infra.security.PermissionChecker;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
@ConditionalOnProperty(prefix = "infra.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SecurityConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PermissionChecker permissionChecker() {
        return new DefaultPermissionChecker();
    }

    @Bean
    public PermissionAspect permissionAspect(PermissionChecker permissionChecker) {
        return new PermissionAspect(permissionChecker);
    }

    /**
     * JWT 签发/解析服务。
     * 业务模块（如 demo-system）注入它来生成 token。
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtTokenService jwtTokenService(JwtProperties properties) {
        return new JwtTokenService(properties);
    }

    /**
     * 把 JWT 过滤器注册到 Servlet 容器。
     *
     * order 放在 TraceIdFilter 之后：
     * - TraceIdFilter：HIGHEST_PRECEDENCE，先生成 traceId
     * - JwtAuthenticationFilter：HIGHEST_PRECEDENCE + 10，再解析 token
     * 这样后续日志里也能带上 traceId。
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new JwtAuthenticationFilter(jwtTokenService));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.setName("jwtAuthenticationFilter");
        return registration;
    }
}

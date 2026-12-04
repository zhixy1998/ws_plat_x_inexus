package com.persee.workstation.infra.config;

import com.persee.workstation.infra.log.RequestLogInterceptor;
import com.persee.workstation.infra.log.TraceIdFilter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final ObjectProvider<RequestLogInterceptor> requestLogInterceptorProvider;

    public WebMvcConfiguration(ObjectProvider<RequestLogInterceptor> requestLogInterceptorProvider) {
        this.requestLogInterceptorProvider = requestLogInterceptorProvider;
    }

    @Bean
    @ConditionalOnProperty(prefix = "infra.log", name = "request-enabled", havingValue = "true", matchIfMissing = true)
    public RequestLogInterceptor requestLogInterceptor() {
        return new RequestLogInterceptor();
    }

    @Bean
    @ConditionalOnProperty(prefix = "infra.log", name = "trace-enabled", havingValue = "true", matchIfMissing = true)
    public TraceIdFilter traceIdFilter() {
        return new TraceIdFilter();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        RequestLogInterceptor interceptor = requestLogInterceptorProvider.getIfAvailable();
        if (interceptor != null) {
            registry.addInterceptor(interceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns("/error", "/actuator/**", "/static/**", "/favicon.ico");
        }
    }
}

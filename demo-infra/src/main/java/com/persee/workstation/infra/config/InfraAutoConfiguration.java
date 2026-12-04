package com.persee.workstation.infra.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@EnableConfigurationProperties({
        TableGuardProperties.class,
        MqttProperties.class,
        com.persee.workstation.infra.security.JwtProperties.class
})
@Import({
        MybatisPlusConfiguration.class,
        CacheConfiguration.class,
        MqttConfiguration.class,
        WebMvcConfiguration.class,
        AuditConfiguration.class,
        SecurityConfiguration.class,
        InfraExceptionHandler.class
})
public class InfraAutoConfiguration {
}

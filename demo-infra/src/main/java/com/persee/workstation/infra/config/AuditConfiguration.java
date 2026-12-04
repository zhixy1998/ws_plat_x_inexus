package com.persee.workstation.infra.config;

import com.persee.workstation.infra.audit.AuditEventPublisher;
import com.persee.workstation.infra.audit.AuditLogAspect;
import com.persee.workstation.infra.audit.LoggingAuditEventPublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "infra.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuditConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditEventPublisher auditEventPublisher() {
        return new LoggingAuditEventPublisher();
    }

    @Bean
    public AuditLogAspect auditLogAspect(AuditEventPublisher publisher) {
        return new AuditLogAspect(publisher);
    }
}

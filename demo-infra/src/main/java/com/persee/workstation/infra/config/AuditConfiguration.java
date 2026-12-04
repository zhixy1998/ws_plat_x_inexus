package com.persee.workstation.infra.config;

import com.persee.workstation.infra.audit.AuditEventPublisher;
import com.persee.workstation.infra.audit.AuditLogAspect;
import com.persee.workstation.infra.audit.DatabaseAuditEventPublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.persee.workstation.infra.audit.mapper.AuditLogMapper;

@Configuration
@ConditionalOnProperty(prefix = "infra.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AuditConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditEventPublisher auditEventPublisher(AuditLogMapper mapper) {
        return new DatabaseAuditEventPublisher(mapper);
    }

    @Bean
    public AuditLogAspect auditLogAspect(AuditEventPublisher publisher) {
        return new AuditLogAspect(publisher);
    }
}

package com.persee.workstation.infra.audit;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggingAuditEventPublisher implements AuditEventPublisher {

    @Override
    public void publish(AuditEvent event) {
        log.info("审计日志: {}", event);
    }
}

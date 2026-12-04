package com.persee.workstation.infra.audit;

public interface AuditEventPublisher {

    void publish(AuditEvent event);
}

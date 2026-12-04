package com.persee.workstation.infra.audit;

import com.persee.workstation.infra.audit.entity.AuditLogEntity;
import com.persee.workstation.infra.audit.mapper.AuditLogMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DatabaseAuditEventPublisher implements AuditEventPublisher {

    private final AuditLogMapper mapper;

    public DatabaseAuditEventPublisher(AuditLogMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void publish(AuditEvent event) {
        AuditLogEntity entity = new AuditLogEntity();
        entity.setTraceId(event.getTraceId());
        entity.setOperator(event.getOperator());
        entity.setModule(event.getModule());
        entity.setOperation(event.getOperation());
        entity.setMethod(event.getMethod());
        entity.setArgs(event.getArgs());
        entity.setIp(event.getIp());
        entity.setDurationMs(event.getDurationMs());
        entity.setSuccess(event.isSuccess());
        entity.setError(event.getError());
        entity.setCreatedAt(event.getTimestamp());
        mapper.insert(entity);
    }

}

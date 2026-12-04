package com.persee.workstation.infra.audit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    private LocalDateTime timestamp;
    private String traceId;
    private String operator;
    private String module;
    private String operation;
    private String method;
    private String args;
    private String ip;
    private long durationMs;
    private boolean success;
    private String error;
}

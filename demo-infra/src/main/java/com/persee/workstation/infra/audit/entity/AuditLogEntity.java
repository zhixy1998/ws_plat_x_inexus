package com.persee.workstation.infra.audit.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@TableName("infra_audit_log")
public class AuditLogEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("trace_id")
    private String traceId;

    private String operator;
    private String module;
    private String operation;
    private String method;
    private String args;
    private String ip;

    @TableField("duration_ms")
    private Long durationMs;

    private Boolean success;
    private String error;

    @TableField("created_at")
    private LocalDateTime createdAt;
}

package com.persee.workstation.infra.config;

import com.persee.workstation.common.result.Result;
import com.persee.workstation.infra.orm.TableIsolationException;
import com.persee.workstation.infra.security.AccessDeniedException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InfraExceptionHandler {

    @ExceptionHandler(TableIsolationException.class)
    public Result<Void> handleTableIsolation(TableIsolationException ex) {
        return Result.failMsg(403, "表访问被拒绝: " + ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Result<Void> handleAccessDenied(AccessDeniedException ex) {
        return Result.failMsg(209, ex.getMessage());
    }
}

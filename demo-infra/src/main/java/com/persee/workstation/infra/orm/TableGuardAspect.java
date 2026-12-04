package com.persee.workstation.infra.orm;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class TableGuardAspect {

    @Around("@annotation(tableGuard) || @within(tableGuard)")
    public Object around(ProceedingJoinPoint joinPoint, TableGuard tableGuard) throws Throwable {
        TableGuardContext.enter(tableGuard.value(), tableGuard.bypass());
        try {
            return joinPoint.proceed();
        } finally {
            TableGuardContext.clear();
        }
    }
}

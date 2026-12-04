package com.persee.workstation.infra.orm;

public class TableIsolationException extends RuntimeException {

    public TableIsolationException(String message) {
        super(message);
    }
}

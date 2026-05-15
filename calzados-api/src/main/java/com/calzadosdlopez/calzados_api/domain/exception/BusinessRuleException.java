package com.calzadosdlopez.calzados_api.domain.exception;

@SuppressWarnings("serial")
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}

package com.kembo.exception;

public class FinanceException {
    private final String errorCode;
    private final String context;

    public FinanceException(String message) {
        this(message, "FIN-001", null);
    }

    public FinanceException(String message, String errorCode, String context) {
        super();
        this.errorCode = errorCode;
        this.context = context;
    }

    public FinanceException(String message, Throwable cause) {
        super();
        this.errorCode = "FIN-002";
        this.context = null;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getContext() {
        return context;
    }

    @Override
    public String toString() {
        return "FinanceException{" +
                "errorCode='" + errorCode + '\'' +
                ", context='" + context + '\'' +
                '}';
    }
}

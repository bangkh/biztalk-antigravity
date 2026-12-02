package com.inspirecamp7.myspringboot4lab.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getDefaultMessage());
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = errorCode.getStatus();
    }

    // Compatibility with exception handling used in exercise 2-2.
    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.httpStatus = status;
        this.errorCode = null;
    }

    public BusinessException(String message) {
        this(message, HttpStatus.EXPECTATION_FAILED);
    }

    public HttpStatus getHttpStatus() { return httpStatus; }
    public ErrorCode getErrorCode() { return errorCode; }
}

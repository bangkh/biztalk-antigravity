package com.inspirecamp7.myspringboot4lab.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    BOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "도서를 찾을 수 없습니다."),
    ISBN_DUPLICATE(HttpStatus.CONFLICT, "중복된 ISBN입니다."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "입력값 검증에 실패했습니다."),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "요청 본문이 올바르지 않습니다."),
    DATA_INTEGRITY(HttpStatus.CONFLICT, "데이터 제약조건에 위배됩니다.");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() { return status; }
    public String getDefaultMessage() { return defaultMessage; }
}

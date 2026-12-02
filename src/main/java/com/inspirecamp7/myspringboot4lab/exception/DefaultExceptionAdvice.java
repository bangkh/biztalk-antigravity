package com.inspirecamp7.myspringboot4lab.exception;

import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DefaultExceptionAdvice {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject> handleBusinessException(BusinessException exception) {
        HttpStatus status = exception.getHttpStatus();
        String code = exception.getErrorCode() == null
                ? "BUSINESS_ERROR" : exception.getErrorCode().name();
        return ResponseEntity.status(status)
                .body(new ErrorObject(status.value(), code, exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorObject> handleValidationException(
            MethodArgumentNotValidException exception) {
        String messages = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(new ErrorObject(
                HttpStatus.BAD_REQUEST.value(), ErrorCode.VALIDATION_FAILED.name(), messages));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorObject> handleInvalidJson(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(new ErrorObject(
                400, ErrorCode.INVALID_REQUEST.name(), "JSON 요청 본문을 읽을 수 없습니다."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorObject> handleDataIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorObject(
                409, ErrorCode.DATA_INTEGRITY.name(), "고유값 중복 또는 데이터 제약조건 위반입니다."));
    }
}

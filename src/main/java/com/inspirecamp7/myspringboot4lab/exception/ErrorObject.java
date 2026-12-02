package com.inspirecamp7.myspringboot4lab.exception;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class ErrorObject {
    private final int statusCode;
    private final String code;
    private final String message;
    private final String timestamp;

    public ErrorObject(int statusCode, String code, String message) {
        this.statusCode = statusCode;
        this.code = code;
        this.message = message;
        this.timestamp = OffsetDateTime.now(ZoneOffset.UTC).toString();
    }

    public ErrorObject(int statusCode, String message) {
        this(statusCode, "ERROR", message);
    }

    public int getStatusCode() { return statusCode; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public String getTimestamp() { return timestamp; }
}

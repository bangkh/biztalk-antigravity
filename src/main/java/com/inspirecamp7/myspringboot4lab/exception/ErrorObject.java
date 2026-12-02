package com.inspirecamp7.myspringboot4lab.exception;

import java.time.LocalDateTime;

public class ErrorObject {
    private final int statusCode;
    private final String message;
    private final String timestamp;

    public ErrorObject(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
        this.timestamp = LocalDateTime.now().toString();
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }
}

package com.navdurga.billing.web;

import org.springframework.http.HttpStatus;

/** An error the caller can understand and fix; the message is shown to the user as-is. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

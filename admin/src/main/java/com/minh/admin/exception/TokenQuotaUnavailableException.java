package com.minh.admin.exception;

public class TokenQuotaUnavailableException extends RuntimeException {

    public TokenQuotaUnavailableException(Throwable cause) {
        super("Token quota service unavailable", cause);
    }
}

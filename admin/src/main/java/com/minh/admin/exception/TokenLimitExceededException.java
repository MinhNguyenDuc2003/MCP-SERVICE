package com.minh.admin.exception;

public class TokenLimitExceededException extends RuntimeException {

    public TokenLimitExceededException(String message) {
        super(message);
    }
}

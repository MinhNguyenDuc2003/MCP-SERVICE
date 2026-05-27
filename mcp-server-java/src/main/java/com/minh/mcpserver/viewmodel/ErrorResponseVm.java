package com.minh.mcpserver.viewmodel;

import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter
public class ErrorResponseVm {
    private int status;
    private String error;
    private String message;
    private ZonedDateTime timestamp;

    public ErrorResponseVm(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = ZonedDateTime.now();
    }
}

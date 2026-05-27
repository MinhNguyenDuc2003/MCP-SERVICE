package com.minh.admin.ingestion.utils;

public class WebPageFetchException extends RuntimeException {
    public WebPageFetchException(String message) { super(message); }
    public WebPageFetchException(String message, Throwable cause) { super(message, cause); }
}

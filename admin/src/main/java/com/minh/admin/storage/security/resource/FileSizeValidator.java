package com.minh.admin.storage.security.resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileSizeValidator {

    private final long maxSize;

    public FileSizeValidator(@Value("${storage.max-object-size-bytes:20971520}") long maxSize) {
        this.maxSize = maxSize;
    }

    public void validate(long size) {
        if (size > maxSize) {
            throw new IllegalArgumentException("File size " + size + " exceeds max allowed " + maxSize + " bytes");
        }
    }
}

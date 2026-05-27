package com.minh.admin.storage.facade;

public record StoredFileMetadata(String checksumSha256, long fileSizeBytes) {}

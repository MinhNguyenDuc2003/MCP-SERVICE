package com.minh.admin.storage.core;

import java.io.IOException;
import java.io.InputStream;

public interface ObjectStorage {
    void store(String storageKey, InputStream inputStream, String contentType) throws IOException;
    InputStream load(String storageKey) throws IOException;
    boolean exists(String storageKey);
    void delete(String storageKey) throws IOException;
}

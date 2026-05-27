package com.minh.admin.storage.local;

import com.minh.admin.storage.core.ObjectStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

@Component
@ConditionalOnProperty(name = "storage.type", havingValue = "local", matchIfMissing = true)
public class LocalObjectStorage implements ObjectStorage {

    private static final Pattern STORAGE_KEY_REGEX = Pattern.compile("^[a-zA-Z0-9/_\\-.]+$");

    private final Path basePath;

    public LocalObjectStorage(@Value("${storage.local.base-path:./data/storage}") String basePath) {
        this.basePath = Path.of(basePath);
    }

    @Override
    public void store(String storageKey, InputStream inputStream, String contentType) throws IOException {
        validateStorageKey(storageKey);
        Path finalPath = resolve(storageKey);
        Path tmpPath = resolveTemp(storageKey);
        Files.createDirectories(finalPath.getParent());
        Files.createDirectories(tmpPath.getParent());
        try {
            try (inputStream) {
                Files.copy(inputStream, tmpPath, StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(tmpPath, finalPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.copy(tmpPath, finalPath, StandardCopyOption.REPLACE_EXISTING);
                Files.delete(tmpPath);
            }
        } catch (IOException ex) {
            try { Files.deleteIfExists(tmpPath); } catch (Exception ignored) {}
            throw ex;
        }
    }

    @Override
    public InputStream load(String storageKey) throws IOException {
        validateStorageKey(storageKey);
        return Files.newInputStream(resolve(storageKey));
    }

    @Override
    public boolean exists(String storageKey) {
        validateStorageKey(storageKey);
        return Files.exists(resolve(storageKey));
    }

    @Override
    public void delete(String storageKey) throws IOException {
        validateStorageKey(storageKey);
        Files.deleteIfExists(resolve(storageKey));
        Files.deleteIfExists(resolveTemp(storageKey));
    }

    private void validateStorageKey(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("storageKey must not be blank");
        if (!STORAGE_KEY_REGEX.matcher(key).matches()) throw new IllegalArgumentException("storageKey contains illegal characters: " + key);
        if (key.contains("..")) throw new IllegalArgumentException("storageKey must not contain '..'");
        if (key.startsWith("/") || key.startsWith("\\")) throw new IllegalArgumentException("storageKey must be a relative path");
    }

    private Path resolve(String storageKey) {
        Path resolved = basePath.resolve(storageKey).normalize();
        ensureInsideBase(resolved);
        return resolved;
    }

    private Path resolveTemp(String storageKey) {
        Path resolved = basePath.resolve("tmp").resolve(storageKey + ".part").normalize();
        ensureInsideBase(resolved);
        return resolved;
    }

    private void ensureInsideBase(Path path) {
        if (!path.startsWith(basePath)) throw new SecurityException("Resolved path escapes basePath: " + path);
    }
}

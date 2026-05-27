package com.minh.admin.storage.facade;

import com.minh.admin.storage.core.ObjectStorage;
import com.minh.admin.storage.security.integrity.ChecksumCalculator;
import com.minh.admin.storage.security.malware.VirusScanner;
import com.minh.admin.storage.security.resource.FileSizeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
@RequiredArgsConstructor
public class SecureObjectStorage {

    private final ObjectStorage delegate;
    private final FileSizeValidator sizeValidator;
    private final ChecksumCalculator checksumCalculator;
    private final VirusScanner virusScanner;

    public StoredFileMetadata store(String storageKey, MultipartFile file) throws IOException {
        sizeValidator.validate(file.getSize());

        Path temp = Files.createTempFile("upload-", ".bin");
        try {
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
            }

            String checksum;
            try (InputStream in = Files.newInputStream(temp)) {
                checksum = checksumCalculator.sha256(in);
            }

            try (InputStream in = Files.newInputStream(temp)) {
                virusScanner.scan(in);
            }

            try (InputStream in = Files.newInputStream(temp)) {
                delegate.store(storageKey, in, file.getContentType());
            }

            return new StoredFileMetadata(checksum, file.getSize());
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}

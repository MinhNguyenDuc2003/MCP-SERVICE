package com.minh.admin.storage.maintenance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
public class StorageTempCleanupJob {

    private final Path basePath;

    public StorageTempCleanupJob(@Value("${storage.local.base-path:./data/storage}") String basePath) {
        this.basePath = Path.of(basePath);
    }

    @Scheduled(cron = "0 0 * * * *")
    public void cleanup() {
        Path tmpDir = basePath.resolve("tmp");
        if (!Files.exists(tmpDir)) return;
        try (var stream = Files.walk(tmpDir)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.getFileName().toString().endsWith(".part"))
                  .filter(p -> isOlderThanOneHour(p))
                  .forEach(p -> {
                      try { Files.deleteIfExists(p); }
                      catch (IOException ex) { log.debug("Failed to delete temp file {}", p, ex); }
                  });
        } catch (IOException ex) {
            log.warn("Error walking tmp dir", ex);
        }
    }

    private boolean isOlderThanOneHour(Path p) {
        try {
            return Files.getLastModifiedTime(p).toInstant().isBefore(Instant.now().minus(1, ChronoUnit.HOURS));
        } catch (IOException ex) {
            return false;
        }
    }
}

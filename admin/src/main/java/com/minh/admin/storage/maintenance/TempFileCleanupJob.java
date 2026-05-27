package com.minh.admin.storage.maintenance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
public class TempFileCleanupJob {

    @Scheduled(cron = "0 0 * * * *")
    public void cleanup() {
        Path tmpDir = Paths.get(System.getProperty("java.io.tmpdir"));
        try (var stream = Files.list(tmpDir)) {
            stream.filter(p -> p.getFileName().toString().startsWith("upload-"))
                  .filter(p -> isOlderThanOneHour(p))
                  .forEach(p -> {
                      try { Files.deleteIfExists(p); }
                      catch (IOException ex) { log.debug("Failed to delete temp file {}", p, ex); }
                  });
        } catch (IOException ex) {
            log.warn("Error listing tmp dir", ex);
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

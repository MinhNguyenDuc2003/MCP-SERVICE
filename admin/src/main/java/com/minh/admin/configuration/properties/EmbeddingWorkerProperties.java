package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "embedding.worker")
@Getter
@Setter
public class EmbeddingWorkerProperties {
    private long pollIntervalMs = 500;
    private int minConcurrency = 1;
    private int maxConcurrency = 16;
    private int batchSize = 4;
    private int stepUp = 1;
    private int stepDown = 1;
}

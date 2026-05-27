package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "storage")
@Getter
@Setter
public class StorageProperties {
    private String type = "local";
    private Local local = new Local();
    private long maxObjectSizeBytes = 20_000_000;

    @Getter
    @Setter
    public static class Local {
        private String basePath = "./data/storage";
    }
}

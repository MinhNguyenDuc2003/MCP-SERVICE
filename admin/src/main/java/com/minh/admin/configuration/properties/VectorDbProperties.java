package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "vector.db.datasource")
@Getter
@Setter
public class VectorDbProperties {
    private String url;
    private String username;
    private String password;
}

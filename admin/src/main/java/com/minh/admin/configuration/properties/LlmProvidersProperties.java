package com.minh.admin.configuration.properties;

import com.minh.enumeration.ProviderType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "llm")
@Getter
@Setter
public class LlmProvidersProperties {
    private Map<ProviderType, LlmProviderConfig> providers = new HashMap<>();
}

package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LlmProviderConfig {
    private String baseUrl;
    private String apiKey;
    private String completionsPath = "/v1/chat/completions";
    private String embeddingsPath = "/v1/embeddings";
}

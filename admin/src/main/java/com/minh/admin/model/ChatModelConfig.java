package com.minh.admin.model;

import com.minh.enumeration.ProviderType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatModelConfig {
    private final ProviderType providerType;
    private final String apiKey;
    private final String baseUrl;
    private final String modelName;
    private final String chatCompletionsPath;
    private final String embeddingsPath;
    private final Float temperature;
    private final Float topP;
    private final Integer maxTokens;
    private final Float frequencyPenalty;
    private final Float presencePenalty;
}

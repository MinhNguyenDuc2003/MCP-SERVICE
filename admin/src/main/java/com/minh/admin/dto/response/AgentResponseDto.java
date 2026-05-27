package com.minh.admin.dto.response;

import com.minh.enumeration.ProviderType;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class AgentResponseDto {
    private final UUID id;
    private final String name;
    private final String description;
    private final String avatar;
    private final boolean active;
    private final ProviderType provider;
    private final String baseUrl;
    private final String apiKey;
    private final String chatCompletionsPath;
    private final String model;
    private final double topP;
    private final double temperature;
    private final int maxTokens;
    private final double frequencyPenalty;
    private final double presencePenalty;
    private final Map<String, Object> settings;
}

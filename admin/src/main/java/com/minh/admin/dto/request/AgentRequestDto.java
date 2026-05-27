package com.minh.admin.dto.request;

import com.minh.enumeration.ProviderType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class AgentRequestDto {

    @NotBlank(message = "Agent name must not be blank")
    @Size(max = 100, message = "Agent name must not exceed 100 characters")
    private String name;

    private String description;

    @Size(max = 5_000_000, message = "Avatar must not exceed 5MB")
    private String avatar;

    private boolean active = true;

    @NotNull(message = "Provider must not be null")
    private ProviderType provider;

    @NotBlank(message = "Base url must not be blank")
    private String baseUrl;

    @NotBlank(message = "Api key must not be blank")
    private String apiKey;

    @NotBlank(message = "Chat completions path must not be blank")
    private String chatCompletionsPath;

    @NotBlank(message = "Model must not be blank")
    @Size(max = 100, message = "Model name must not exceed 100 characters")
    private String model;

    @DecimalMin(value = "0.0", inclusive = true, message = "TopP must be at least 0.0")
    @DecimalMax(value = "1.0", inclusive = true, message = "TopP must not exceed 1.0")
    private double topP = 1.0;

    @DecimalMin(value = "0.0", inclusive = true, message = "Temperature must be at least 0.0")
    @DecimalMax(value = "2.0", inclusive = true, message = "Temperature must not exceed 2.0")
    private double temperature = 1.0;

    @Min(value = 1,      message = "Max tokens must be at least 1")
    @Max(value = 128000, message = "Max tokens must not exceed 128000")
    private int maxTokens = 2048;

    @DecimalMin(value = "-2.0", inclusive = true, message = "Frequency penalty must be at least -2.0")
    @DecimalMax(value = "2.0",  inclusive = true, message = "Frequency penalty must not exceed 2.0")
    private double frequencyPenalty = 0.0;

    @DecimalMin(value = "-2.0", inclusive = true, message = "Presence penalty must be at least -2.0")
    @DecimalMax(value = "2.0",  inclusive = true, message = "Presence penalty must not exceed 2.0")
    private double presencePenalty = 0.0;

    private Map<String, Object> settings;
}

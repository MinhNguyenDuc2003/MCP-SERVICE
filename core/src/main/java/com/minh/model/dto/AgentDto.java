package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.minh.enumeration.ProviderType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class AgentDto extends BaseDto {

    private UUID id;
    private String name;
    private String description;
    private String avatar;
    private ProviderType provider;
    private String baseUrl;
    private String apiKey;
    private String chatCompletionsPath;
    private String model;
    private BigDecimal temperature;
    private Integer maxTokens;
    private BigDecimal topP;
    private BigDecimal frequencyPenalty;
    private BigDecimal presencePenalty;
    private String settings;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private String createdByUserId;
    private String updatedByUserId;
}

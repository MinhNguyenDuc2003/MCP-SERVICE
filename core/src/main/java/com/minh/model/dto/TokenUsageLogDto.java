package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.minh.enumeration.TokenOperation;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class TokenUsageLogDto extends BaseDto {

    private UUID id;
    private String userId;
    private UUID agentId;
    private String organizationId;
    private String provider;
    private String model;
    private TokenOperation operation;
    private String toolName;
    private Long promptTokens;
    private Long completionTokens;
    private Long totalTokens;
    private String correlationId;
    private UUID conversationId;
    private UUID messageId;
    private UUID jobId;
    private LocalDateTime createdAt;
    private LocalDate usageDate;
}

package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.minh.enumeration.KnowledgeSourceType;
import com.minh.enumeration.KnowledgeStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class AgentKnowledgeDto extends BaseDto {

    private UUID id;
    private UUID agentId;
    private String name;
    private KnowledgeSourceType sourceType;
    private String sourceUri;
    private String originalFileName;
    private String storageKey;
    private String checksumSha256;
    private Long fileSizeBytes;
    private String metadata;
    private KnowledgeStatus status;
    private LocalDateTime lastProcessedAt;
    private String errorMessage;
    private LocalDateTime deletedAt;
}

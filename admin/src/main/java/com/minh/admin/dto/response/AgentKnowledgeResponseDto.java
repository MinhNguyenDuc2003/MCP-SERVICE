package com.minh.admin.dto.response;

import com.minh.enumeration.KnowledgeSourceType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class AgentKnowledgeResponseDto {
    private final UUID id;
    private final UUID agentId;
    private final String name;
    private final KnowledgeSourceType sourceType;
    private final String sourceUri;
    private final Map<String, Object> metadata;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;
}

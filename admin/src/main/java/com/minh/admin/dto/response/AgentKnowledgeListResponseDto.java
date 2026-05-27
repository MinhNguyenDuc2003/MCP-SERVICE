package com.minh.admin.dto.response;

import com.minh.enumeration.KnowledgeSourceType;
import com.minh.enumeration.KnowledgeStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class AgentKnowledgeListResponseDto {
    private final UUID id;
    private final String name;
    private final KnowledgeSourceType type;
    private final String sourceUri;
    private final String availableTo;
    private final String usage;
    private final String lastModifiedBy;
    private final String lastModifiedWhen;
    private final KnowledgeStatus status;
}

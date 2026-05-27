package com.minh.admin.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class AgentToolResponseDto {
    private final UUID toolId;
    private final String toolName;
    private final String toolType;
    private final String availableTo;
    private final String lastModifiedBy;
    private final String lastModifiedWhen;
    private final boolean enabled;
}

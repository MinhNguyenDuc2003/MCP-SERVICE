package com.minh.admin.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ToolWithAssignmentResponseDto {
    private final UUID toolId;
    private final String toolName;
    private final String toolDescription;
    private final boolean assigned;
}

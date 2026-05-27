package com.minh.admin.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class ToolResponseDto {
    private final UUID id;
    private final String name;
    private final String type;
    private final String description;
    private final Map<String, Object> definition;
    private final boolean active;
}

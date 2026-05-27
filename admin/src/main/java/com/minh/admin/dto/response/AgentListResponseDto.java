package com.minh.admin.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class AgentListResponseDto {
    private final UUID id;
    private final String name;
    private final String avatar;
    private final String model;
    private final String lastModifiedBy;
    private final String lastModifiedWhen;
    private final String lastPublishedWhen;
    private final String owner;
    private final String status;
}

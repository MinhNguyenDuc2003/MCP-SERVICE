package com.minh.admin.usage.query.dto.response.agent;

import java.util.UUID;

public record UsageByAgentRowDto(UUID agentId, String agentName, long promptTokens, long completionTokens, long totalTokens) {}

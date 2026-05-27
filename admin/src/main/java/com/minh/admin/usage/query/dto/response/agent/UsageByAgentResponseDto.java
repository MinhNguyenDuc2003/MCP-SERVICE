package com.minh.admin.usage.query.dto.response.agent;

import java.time.LocalDate;
import java.util.List;

public record UsageByAgentResponseDto(LocalDate from, LocalDate to, List<UsageByAgentRowDto> rows) {}

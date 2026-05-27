package com.minh.admin.usage.query.dto.response.user;

import java.time.LocalDate;
import java.util.List;

public record UsageByUserResponseDto(LocalDate from, LocalDate to, List<UsageByUserRowDto> rows) {}

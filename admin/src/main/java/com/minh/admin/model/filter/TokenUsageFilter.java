package com.minh.admin.model.filter;

import com.minh.model.ApiFilter;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class TokenUsageFilter extends ApiFilter<Object> {

    private UUID agentId;
    private String userId;
    private LocalDate fromDate;
    private LocalDate toDate;
}

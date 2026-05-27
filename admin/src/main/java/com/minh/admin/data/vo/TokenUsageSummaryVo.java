package com.minh.admin.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenUsageSummaryVo {

    private LocalDate fromDate;
    private LocalDate toDate;
    private UUID agentId;
    private String agentName;
    private String userId;
    private Long totalPromptTokens;
    private Long totalCompletionTokens;
    private Long totalTokens;
    private String operation;
    private String model;
}

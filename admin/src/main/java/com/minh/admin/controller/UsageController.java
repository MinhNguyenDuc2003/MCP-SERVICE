package com.minh.admin.controller;

import com.minh.admin.data.vo.TokenUsageLogVo;
import com.minh.admin.data.vo.TokenUsageSummaryVo;
import com.minh.admin.model.filter.TokenUsageFilter;
import com.minh.admin.service.TokenUsageService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Token Usage")
@RestController
@RequestMapping(EndPoint.Usage.USAGE)
@RequiredArgsConstructor
public class UsageController {

    private final TokenUsageService tokenUsageService;

    @PostMapping("/paging")
    public ApiResponse<Page<TokenUsageLogVo>> getPaging(@RequestBody TokenUsageFilter filter) {
        return ApiResponse.ok(tokenUsageService.getPaging(filter));
    }

    @GetMapping("/summary")
    public ApiResponse<List<TokenUsageSummaryVo>> getSummary(
            @RequestParam(required = false) UUID agentId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ApiResponse.ok(tokenUsageService.getSummary(agentId, userId, fromDate, toDate));
    }

    @GetMapping("/freshness")
    public ApiResponse<LocalDate> getFreshness() {
        return ApiResponse.ok(tokenUsageService.getAggregationFreshness());
    }
}

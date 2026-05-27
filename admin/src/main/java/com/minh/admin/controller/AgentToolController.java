package com.minh.admin.controller;

import com.minh.admin.data.vo.AgentToolVo;
import com.minh.admin.dto.AgentToolStatusDto;
import com.minh.admin.dto.response.ToolWithAssignmentResponseDto;
import com.minh.admin.service.AgentToolService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Agent Tool Management")
@RestController
@RequestMapping(EndPoint.Agent.AGENT_TOOLS)
@RequiredArgsConstructor
public class AgentToolController {

    private final AgentToolService agentToolService;

    @GetMapping
    public ApiResponse<List<AgentToolVo>> getTools(@PathVariable UUID agentId) {
        return ApiResponse.ok(agentToolService.getToolsByAgent(agentId));
    }

    @PostMapping
    public ApiResponse<AgentToolVo> assignTool(@PathVariable UUID agentId,
                                                @RequestBody AssignToolRequest request) {
        return ApiResponse.ok(agentToolService.assignTool(agentId, request.getToolId(), request.getConfig()));
    }

    @DeleteMapping("/{toolId}")
    public ApiResponse<Void> removeTool(@PathVariable UUID agentId, @PathVariable UUID toolId) {
        agentToolService.removeTool(agentId, toolId);
        return ApiResponse.ok();
    }

    @GetMapping("/with-status")
    public ApiResponse<List<ToolWithAssignmentResponseDto>> getToolsWithAssignmentStatus(@PathVariable UUID agentId) {
        return ApiResponse.ok(agentToolService.getToolsWithAssignmentStatus(agentId));
    }

    @PatchMapping("/{toolId}/status")
    public ApiResponse<AgentToolVo> updateToolStatus(@PathVariable UUID agentId,
                                                      @PathVariable UUID toolId,
                                                      @RequestBody AgentToolStatusDto request) {
        return ApiResponse.ok(agentToolService.updateToolStatus(agentId, toolId, request.status()));
    }

    @Getter
    @Setter
    public static class AssignToolRequest {
        private UUID toolId;
        private String config;
    }
}

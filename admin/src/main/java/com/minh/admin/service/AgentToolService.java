package com.minh.admin.service;

import com.minh.admin.data.vo.AgentToolVo;
import com.minh.admin.dto.response.ToolWithAssignmentResponseDto;

import java.util.List;
import java.util.UUID;

public interface AgentToolService {

    List<AgentToolVo> getToolsByAgent(UUID agentId);

    List<ToolWithAssignmentResponseDto> getToolsWithAssignmentStatus(UUID agentId);

    AgentToolVo assignTool(UUID agentId, UUID toolId, String config);

    void removeTool(UUID agentId, UUID toolId);

    AgentToolVo updateToolStatus(UUID agentId, UUID toolId, boolean active);
}

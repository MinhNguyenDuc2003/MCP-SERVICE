package com.minh.admin.component;

import com.minh.admin.data.entity.AgentToolEntity;
import com.minh.admin.data.entity.ToolEntity;
import com.minh.admin.data.repository.AgentToolRepository;
import com.minh.admin.data.repository.ToolRepository;
import com.minh.admin.service.TokenMeteringService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ToolExecutionFacade {

    private final AgentToolRepository agentToolRepository;
    private final ToolRepository toolRepository;
    private final FilteredToolCallbackProvider filteredToolCallbackProvider;
    private final GlobalToolCallbackProvider globalToolCallbackProvider;
    private final TokenMeteringService tokenMeteringService;

    public List<ToolCallback> createToolCallbacks(String userId, UUID agentId, String correlationId) {
        List<UUID> toolIds = agentToolRepository.findAllByAgentIdAndActiveIsTrue(agentId)
                .stream()
                .map(AgentToolEntity::getToolId)
                .toList();

        Set<String> allowedToolNames = toolRepository.findAllById(toolIds)
                .stream()
                .map(ToolEntity::getName)
                .collect(Collectors.toSet());

        List<ToolCallback> allCallbacks = globalToolCallbackProvider.getToolCallbacks();

        return filteredToolCallbackProvider
                .filterCallbacksByToolNames(allCallbacks, List.copyOf(allowedToolNames))
                .stream()
                .map(cb -> (ToolCallback) new MeteredToolCallback(
                        cb, tokenMeteringService, userId, agentId, correlationId))
                .toList();
    }
}

package com.minh.admin.component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.admin.data.entity.ToolEntity;
import com.minh.admin.data.repository.ToolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppListener {

    private final ToolCallbackProvider toolCallbackProvider;
    private final ToolRepository toolRepository;
    private final ObjectMapper objectMapper;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        initializeTool();
    }

    private void initializeTool() {
        List<ToolEntity> allToolEntities = toolRepository.findAll();
        ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();

        if (toolCallbacks.length == 0 && allToolEntities.isEmpty()) return;

        List<ToolEntity> activeTools = allToolEntities.stream()
                .filter(t -> Boolean.TRUE.equals(t.getActive()))
                .toList();

        if (toolCallbacks.length > 0) {
            Arrays.stream(toolCallbacks).forEach(callback -> {
                var def = callback.getToolDefinition();
                String toolName = def.name();
                boolean exists = allToolEntities.stream().anyMatch(t -> toolName.equals(t.getName()));
                if (!exists) {
                    try {
                        Map<String, Object> definition = objectMapper.readValue(
                                def.inputSchema(), new TypeReference<>() {});
                        ToolEntity entity = new ToolEntity();
                        entity.setName(toolName);
                        entity.setType("MCP");
                        entity.setDescription(def.description());
                        entity.setDefinition(objectMapper.writeValueAsString(definition));
                        toolRepository.save(entity);
                        log.info("Registered MCP tool: {}", toolName);
                    } catch (Exception e) {
                        log.warn("Failed to register MCP tool '{}': {}", toolName, e.getMessage());
                    }
                }
            });
        }

        if (toolCallbacks.length == 0 && !activeTools.isEmpty()) {
            activeTools.forEach(t -> {
                t.setActive(false);
                t.setDeletedAt(LocalDateTime.now());
            });
            toolRepository.saveAll(activeTools);
            log.info("Soft-deleted {} tool(s) — no MCP tools registered", activeTools.size());
        }
    }
}

package com.minh.admin.component;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class FilteredToolCallbackProvider {

    public List<ToolCallback> filterCallbacksByToolNames(List<ToolCallback> callbacks,
                                                          List<String> allowedTools) {
        if (allowedTools.isEmpty()) return List.of();

        Set<String> allowed = Set.copyOf(allowedTools);
        return callbacks.stream()
                .filter(cb -> cb.getToolDefinition() != null
                        && allowed.contains(cb.getToolDefinition().name()))
                .toList();
    }
}

package com.minh.admin.component;

import com.minh.admin.service.ToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GlobalToolCallbackProvider {

    private final ToolCallbackProvider delegate;
    private final ToolService toolService;

    public List<ToolCallback> getToolCallbacks() {
        List<ToolCallback> result = new ArrayList<>(Arrays.asList(delegate.getToolCallbacks()));
        result.addAll(toolService.loadExternalToolCallbacks());
        return result;
    }
}

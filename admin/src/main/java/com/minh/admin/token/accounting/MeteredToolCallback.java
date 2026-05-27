package com.minh.admin.token.accounting;

import com.minh.enumeration.TokenOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.util.UUID;

@RequiredArgsConstructor
public class MeteredToolCallback implements ToolCallback {

    private final ToolCallback delegate;
    private final TokenMeteringService tokenMeteringService;
    private final String userId;
    private final UUID agentId;
    private final String rootCorrelationId;

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public String call(String arguments) {
        String toolName = delegate.getToolDefinition().name();
        String toolCorrelationId = rootCorrelationId + ":tool:" + toolName;
        String result = delegate.call(arguments);
        tokenMeteringService.record(userId, agentId, TokenOperation.TOOL,
                ZERO_USAGE, toolName, toolCorrelationId);
        return result;
    }

    private static final Usage ZERO_USAGE = new Usage() {
        public Integer getPromptTokens() { return 0; }
        public Integer getCompletionTokens() { return 0; }
        public Object getNativeUsage() { return null; }
    };
}

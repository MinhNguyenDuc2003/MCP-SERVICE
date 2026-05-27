package com.minh.mcpserver.service;

import com.minh.mcpserver.constants.McpServerConstants;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class DatetimeTool {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(McpServerConstants.FULL_DATETIME_FORMAT);

    @Tool(description = "Return current datetime in UTC format")
    public ToolResponseMessage.ToolResponse getCurrentDatetime() {
        String now = LocalDateTime.now(ZoneOffset.UTC).format(FORMATTER);
        return new ToolResponseMessage.ToolResponse(
                UUID.randomUUID().toString(),
                "Result of getCurrentDatetime tool",
                now
        );
    }
}

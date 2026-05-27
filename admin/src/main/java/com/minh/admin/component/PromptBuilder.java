package com.minh.admin.component;

import com.minh.admin.dto.ChatRequestDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {

    public String build(ChatRequestDto request, List<String> history, String summary) {
        StringBuilder sb = new StringBuilder();
        if (summary != null && !summary.isBlank()) {
            sb.append("Conversation summary so far:\n")
              .append(summary).append("\n\n");
        }
        sb.append("User question: ").append(request.getQuestion()).append("\n");
        if (!history.isEmpty()) {
            sb.append("Chat history:\n");
            history.forEach(line -> sb.append(line).append("\n"));
            sb.append("\n");
        }
        return sb.toString();
    }
}

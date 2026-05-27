package com.minh.admin.chat;

import com.minh.admin.chat.handlers.ChatModelHandler;
import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatModelOrchestrator {

    private final List<ChatModelHandler> handlers;

    public ChatModel createChatModel(ChatModelConfig config) {
        return resolveHandler(config.getProviderType()).createChatModel(config);
    }

    private ChatModelHandler resolveHandler(ProviderType providerType) {
        return handlers.stream()
                .filter(h -> h.supports(providerType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No ChatModelHandler registered for provider: " + providerType));
    }
}

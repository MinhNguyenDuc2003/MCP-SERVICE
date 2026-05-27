package com.minh.admin.chat.handlers;

import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import org.springframework.ai.chat.model.ChatModel;

public interface ChatModelHandler {
    boolean supports(ProviderType providerType);
    ChatModel createChatModel(ChatModelConfig config);
}

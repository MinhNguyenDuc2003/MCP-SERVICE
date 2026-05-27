package com.minh.admin.chat.handlers;

import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class AnthropicChatModelHandler implements ChatModelHandler {

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.ANTHROPIC;
    }

    @Override
    public ChatModel createChatModel(ChatModelConfig config) {
        throw new UnsupportedOperationException(
                "Anthropic is not yet supported. Support will be added in future versions.");
    }
}

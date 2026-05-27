package com.minh.admin.chat.handlers;

import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class BedrockChatModelHandler implements ChatModelHandler {

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.BEDROCK;
    }

    @Override
    public ChatModel createChatModel(ChatModelConfig config) {
        throw new UnsupportedOperationException(
                "Bedrock is not yet supported. Support will be added in future versions.");
    }
}

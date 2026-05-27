package com.minh.admin.chat.handlers;

import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.http.policy.FixedDelayOptions;
import com.azure.core.http.policy.RetryOptions;
import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.azure.openai.AzureOpenAiChatModel;
import org.springframework.ai.azure.openai.AzureOpenAiChatOptions;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AzureOpenAiChatModelHandler implements ChatModelHandler {

    private final ToolCallingManager toolCallingManager;
    private final ObservationRegistry observationRegistry;

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.AZURE_OPENAI;
    }

    @Override
    public ChatModel createChatModel(ChatModelConfig config) {
        OpenAIClientBuilder clientBuilder = new OpenAIClientBuilder()
                .credential(new AzureKeyCredential(config.getApiKey()))
                .endpoint(config.getBaseUrl())
                .retryOptions(new RetryOptions(new FixedDelayOptions(0, Duration.ZERO))
                        .setShouldRetryCondition(ctx -> false));

        AzureOpenAiChatOptions.Builder opts = AzureOpenAiChatOptions.builder()
                .deploymentName(config.getModelName());

        if (config.getTemperature() != null)      opts.temperature(config.getTemperature().doubleValue());
        if (config.getTopP() != null)             opts.topP(config.getTopP().doubleValue());
        if (config.getFrequencyPenalty() != null) opts.frequencyPenalty(config.getFrequencyPenalty().doubleValue());
        if (config.getPresencePenalty() != null)  opts.presencePenalty(config.getPresencePenalty().doubleValue());
        if (config.getMaxTokens() != null)        opts.maxTokens(config.getMaxTokens());

        return AzureOpenAiChatModel.builder()
                .openAIClientBuilder(clientBuilder)
                .defaultOptions(opts.build())
                .toolCallingManager(toolCallingManager)
                .observationRegistry(observationRegistry)
                .build();
    }
}

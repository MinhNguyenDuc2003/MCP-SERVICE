package com.minh.admin.chat.handlers;

import com.minh.admin.component.SimpleApiKey;
import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.http.HttpHeaders;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OpenAiChatModelHandler implements ChatModelHandler {

    private final ToolCallingManager toolCallingManager;
    private final RetryTemplate noRetryTemplate;
    private final ObservationRegistry observationRegistry;

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.OPENAI;
    }

    @Override
    public ChatModel createChatModel(ChatModelConfig config) {
        OpenAiApi openAiApi = new OpenAiApi(
                config.getBaseUrl(),
                new SimpleApiKey(config.getApiKey()),
                new HttpHeaders(),
                config.getChatCompletionsPath(),
                config.getEmbeddingsPath(),
                RestClient.builder(),
                WebClient.builder(),
                new DefaultResponseErrorHandler()
        );

        OpenAiChatOptions.Builder opts = OpenAiChatOptions.builder()
                .model(config.getModelName());

        if (config.getTemperature() != null)      opts.temperature(config.getTemperature().doubleValue());
        if (config.getTopP() != null)             opts.topP(config.getTopP().doubleValue());
        if (config.getMaxTokens() != null)        opts.maxTokens(config.getMaxTokens());
        if (config.getFrequencyPenalty() != null) opts.frequencyPenalty(config.getFrequencyPenalty().doubleValue());
        if (config.getPresencePenalty() != null)  opts.presencePenalty(config.getPresencePenalty().doubleValue());

        return new OpenAiChatModel(openAiApi, opts.build(), toolCallingManager,
                noRetryTemplate, observationRegistry);
    }
}

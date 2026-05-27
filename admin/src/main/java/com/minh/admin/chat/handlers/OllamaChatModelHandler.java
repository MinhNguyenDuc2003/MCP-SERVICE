package com.minh.admin.chat.handlers;

import com.minh.admin.model.ChatModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OllamaChatModelHandler implements ChatModelHandler {

    private final ToolCallingManager toolCallingManager;
    private final RetryTemplate noRetryTemplate;
    private final ObservationRegistry observationRegistry;

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.OLLAMA;
    }

    @Override
    public ChatModel createChatModel(ChatModelConfig config) {
        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl(config.getBaseUrl())
                .restClientBuilder(RestClient.builder())
                .webClientBuilder(WebClient.builder())
                .responseErrorHandler(new DefaultResponseErrorHandler())
                .build();

        OllamaOptions.Builder opts = OllamaOptions.builder()
                .model(config.getModelName());

        if (config.getTemperature() != null) opts.temperature(config.getTemperature().doubleValue());
        if (config.getTopP() != null)        opts.topP(config.getTopP().doubleValue());
        if (config.getMaxTokens() != null)   opts.numPredict(config.getMaxTokens());

        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .defaultOptions(opts.build())
                .toolCallingManager(toolCallingManager)
                .observationRegistry(observationRegistry)
                .build();
    }
}

package com.minh.admin.embedding.handlers;

import com.minh.admin.configuration.properties.LlmProviderConfig;
import com.minh.admin.configuration.properties.LlmProvidersProperties;
import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.ollama.management.ModelManagementOptions;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class OllamaEmbeddingModelHandler implements EmbeddingModelHandler {

    private final LlmProvidersProperties providerProps;
    private final ObservationRegistry observationRegistry;

    public OllamaEmbeddingModelHandler(LlmProvidersProperties providerProps,
                                        ObservationRegistry observationRegistry) {
        this.providerProps = providerProps;
        this.observationRegistry = observationRegistry;
    }

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.OLLAMA;
    }

    @Override
    public EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config) {
        LlmProviderConfig provider = providerProps.getProviders().get(ProviderType.OLLAMA);
        if (provider == null) throw new IllegalStateException(
                "Provider configuration for OLLAMA is missing under llm.providers");

        OllamaApi ollamaApi = OllamaApi.builder()
                .baseUrl(provider.getBaseUrl())
                .restClientBuilder(RestClient.builder())
                .webClientBuilder(WebClient.builder())
                .responseErrorHandler(new DefaultResponseErrorHandler())
                .build();

        OllamaOptions options = OllamaOptions.builder()
                .model(config.getModel())
                .build();

        return new OllamaEmbeddingModel(ollamaApi, options, observationRegistry,
                ModelManagementOptions.builder().build());
    }
}

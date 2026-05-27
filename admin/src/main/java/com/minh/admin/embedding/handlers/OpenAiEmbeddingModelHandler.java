package com.minh.admin.embedding.handlers;

import com.minh.admin.component.SimpleApiKey;
import com.minh.admin.configuration.properties.LlmProviderConfig;
import com.minh.admin.configuration.properties.LlmProvidersProperties;
import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.http.HttpHeaders;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class OpenAiEmbeddingModelHandler implements EmbeddingModelHandler {

    private final LlmProvidersProperties providerProps;
    private final ObservationRegistry observationRegistry;

    public OpenAiEmbeddingModelHandler(LlmProvidersProperties providerProps,
                                        ObservationRegistry observationRegistry) {
        this.providerProps = providerProps;
        this.observationRegistry = observationRegistry;
    }

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.OPENAI;
    }

    @Override
    public EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config) {
        LlmProviderConfig provider = providerProps.getProviders().get(ProviderType.OPENAI);
        if (provider == null) throw new IllegalStateException(
                "Provider configuration for OPENAI is missing under llm.providers");

        OpenAiApi api = new OpenAiApi(
                provider.getBaseUrl(),
                new SimpleApiKey(provider.getApiKey()),
                new HttpHeaders(),
                provider.getCompletionsPath(),
                provider.getEmbeddingsPath(),
                RestClient.builder(),
                WebClient.builder(),
                new DefaultResponseErrorHandler()
        );

        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .model(config.getModel())
                .build();

        return new OpenAiEmbeddingModel(api, MetadataMode.EMBED, options,
                RetryTemplate.defaultInstance(), observationRegistry);
    }
}

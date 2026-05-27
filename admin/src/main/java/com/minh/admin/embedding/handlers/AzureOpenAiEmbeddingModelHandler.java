package com.minh.admin.embedding.handlers;

import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.http.policy.FixedDelayOptions;
import com.azure.core.http.policy.RetryOptions;
import com.minh.admin.configuration.properties.LlmProviderConfig;
import com.minh.admin.configuration.properties.LlmProvidersProperties;
import com.minh.admin.embedding.config.EmbeddingModelConfig;
import com.minh.enumeration.ProviderType;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingModel;
import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingOptions;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AzureOpenAiEmbeddingModelHandler implements EmbeddingModelHandler {

    private final LlmProvidersProperties providerProps;
    private final ObservationRegistry observationRegistry;

    public AzureOpenAiEmbeddingModelHandler(LlmProvidersProperties providerProps,
                                              ObservationRegistry observationRegistry) {
        this.providerProps = providerProps;
        this.observationRegistry = observationRegistry;
    }

    @Override
    public boolean supports(ProviderType providerType) {
        return providerType == ProviderType.AZURE_OPENAI;
    }

    @Override
    public EmbeddingModel createEmbeddingModel(EmbeddingModelConfig config) {
        LlmProviderConfig provider = providerProps.getProviders().get(ProviderType.AZURE_OPENAI);
        if (provider == null) throw new IllegalStateException(
                "Provider configuration for AZURE_OPENAI is missing under llm.providers");

        RetryOptions retryOptions = new RetryOptions(
                new FixedDelayOptions(0, Duration.ZERO))
                .setShouldRetryCondition(ctx -> false);

        var client = new OpenAIClientBuilder()
                .credential(new AzureKeyCredential(provider.getApiKey()))
                .endpoint(provider.getBaseUrl())
                .retryOptions(retryOptions)
                .buildClient();

        AzureOpenAiEmbeddingOptions options = AzureOpenAiEmbeddingOptions.builder()
                .deploymentName(config.getModel())
                .build();

        return new AzureOpenAiEmbeddingModel(client, MetadataMode.EMBED, options, observationRegistry);
    }
}

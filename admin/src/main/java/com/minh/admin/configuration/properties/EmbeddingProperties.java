package com.minh.admin.configuration.properties;

import com.minh.enumeration.ProviderType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "embedding")
@Getter
@Setter
public class EmbeddingProperties {
    private ProviderType provider = ProviderType.OPENAI;
    private String model = "text-embedding-3-small";
    private int dimension = 1536;
    private EmbeddingVectorStoreProperties vectorStore = new EmbeddingVectorStoreProperties();
}

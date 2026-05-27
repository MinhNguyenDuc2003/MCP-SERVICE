package com.minh.admin.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    private static final int MAX_IN_MEMORY_BYTES = 4 * 1024 * 1024;

    @Bean
    public RestClient webFetcherRestClient() {
        return RestClient.builder()
                .defaultHeader("User-Agent", "MCP-Admin-Bot/1.0")
                .build();
    }

    @Bean("crawlerWebClient")
    public WebClient crawlerWebClient() {
        return WebClient
                .builder()
                .codecs(configurer ->
                        configurer.defaultCodecs()
                                .maxInMemorySize(MAX_IN_MEMORY_BYTES)
                )
                .defaultHeader(
                        HttpHeaders.USER_AGENT,
                        "Mozilla/5.0"
                )
                .build();
    }

}

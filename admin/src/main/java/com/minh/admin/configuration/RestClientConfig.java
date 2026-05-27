package com.minh.admin.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.policy.NeverRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        return RestClient.builder().build();
    }

    @Bean
    public RetryTemplate noRetryTemplate() {
        RetryTemplate template = new RetryTemplate();
        template.setRetryPolicy(new NeverRetryPolicy());
        return template;
    }
}

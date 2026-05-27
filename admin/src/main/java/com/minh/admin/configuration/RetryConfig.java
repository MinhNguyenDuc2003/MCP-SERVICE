package com.minh.admin.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

@Configuration
public class RetryConfig {

    @Bean
    public RetryTemplate retryTemplate() {
        return RetryTemplate
                .builder()
                .maxAttempts(1) // no retry
                .fixedBackoff(1)
                .retryOn(Exception.class)
                .build();
    }

}

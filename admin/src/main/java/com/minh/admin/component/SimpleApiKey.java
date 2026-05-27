package com.minh.admin.component;

import org.springframework.ai.model.ApiKey;

public record SimpleApiKey(String value) implements ApiKey {
    @Override
    public String getValue() {
        return value;
    }
}

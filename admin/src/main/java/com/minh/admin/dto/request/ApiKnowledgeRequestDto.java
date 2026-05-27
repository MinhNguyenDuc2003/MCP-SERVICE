package com.minh.admin.dto.request;

import com.minh.enumeration.KnowledgeSourceType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class ApiKnowledgeRequestDto implements AgentKnowledgeRequestDto {

    @NotBlank private String apiUrl;
    @NotBlank private String apiMethod;

    @Override
    public KnowledgeSourceType getSourceType() { return KnowledgeSourceType.API; }

    @Override
    public String getSourceUri() { return apiUrl; }

    @Override
    public Map<String, Object> getMetadata() {
        return Map.of("apiUrl", apiUrl, "method", apiMethod);
    }
}

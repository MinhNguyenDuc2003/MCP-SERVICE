package com.minh.admin.dto.request;

import com.minh.enumeration.KnowledgeSourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class UrlKnowledgeRequestDto implements AgentKnowledgeRequestDto {

    @NotBlank
    @Pattern(regexp = "https?://.*", message = "Must be a valid URL")
    private String url;

    @Override
    public KnowledgeSourceType getSourceType() { return KnowledgeSourceType.WEB_URL; }

    @Override
    public String getSourceUri() { return url; }

    @Override
    public Map<String, Object> getMetadata() { return Map.of("url", url); }
}

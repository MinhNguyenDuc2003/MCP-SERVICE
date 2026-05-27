package com.minh.admin.dto.request;

import com.minh.enumeration.KnowledgeSourceType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class InlineKnowledgeRequestDto implements AgentKnowledgeRequestDto {

    @NotBlank
    private String inlineContent;

    @Override
    public KnowledgeSourceType getSourceType() { return KnowledgeSourceType.INLINE; }

    @Override
    public String getSourceUri() { return null; }

    @Override
    public Map<String, Object> getMetadata() { return Map.of("content", inlineContent); }
}

package com.minh.admin.dto.request;

import com.minh.enumeration.KnowledgeSourceType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class SitemapKnowledgeRequestDto implements AgentKnowledgeRequestDto {

    @NotBlank
    private String sitemapUrl;

    @Override
    public KnowledgeSourceType getSourceType() { return KnowledgeSourceType.SITEMAP; }

    @Override
    public String getSourceUri() { return sitemapUrl; }

    @Override
    public Map<String, Object> getMetadata() { return Map.of("sitemapUrl", sitemapUrl); }
}

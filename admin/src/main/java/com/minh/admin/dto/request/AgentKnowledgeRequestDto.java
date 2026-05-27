package com.minh.admin.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.minh.enumeration.KnowledgeSourceType;

import java.util.Map;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "sourceType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = UrlKnowledgeRequestDto.class,      name = "WEB_URL"),
    @JsonSubTypes.Type(value = SitemapKnowledgeRequestDto.class,  name = "SITEMAP"),
    @JsonSubTypes.Type(value = InlineKnowledgeRequestDto.class,   name = "INLINE"),
    @JsonSubTypes.Type(value = DatabaseKnowledgeRequestDto.class, name = "DATABASE"),
    @JsonSubTypes.Type(value = ApiKnowledgeRequestDto.class,      name = "API"),
})
public interface AgentKnowledgeRequestDto {
    KnowledgeSourceType getSourceType();
    String getSourceUri();
    Map<String, Object> getMetadata();
}

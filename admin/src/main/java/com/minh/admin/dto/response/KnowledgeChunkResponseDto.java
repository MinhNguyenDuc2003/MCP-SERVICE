package com.minh.admin.dto.response;

import com.minh.admin.data.entity.KnowledgeChunkEntity;
import lombok.Builder;
import lombok.Getter;
import org.springframework.ai.document.Document;

import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class KnowledgeChunkResponseDto {
    private final UUID id;
    private final String content;
    private final Map<String, Object> metadata;

    public static KnowledgeChunkResponseDto from(KnowledgeChunkEntity entity) {
        return KnowledgeChunkResponseDto.builder()
                .id(entity.getId())
                .content(entity.getContent())
                .metadata(Map.of())
                .build();
    }

    public static KnowledgeChunkResponseDto fromDocument(Document doc) {
        return KnowledgeChunkResponseDto.builder()
                .id(UUID.fromString(doc.getId()))
                .content(doc.getText())
                .metadata(doc.getMetadata())
                .build();
    }
}

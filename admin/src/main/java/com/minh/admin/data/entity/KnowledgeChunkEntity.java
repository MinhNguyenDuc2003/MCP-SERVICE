package com.minh.admin.data.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "knowledge_chunk",
        uniqueConstraints = @UniqueConstraint(name = "uq_chunk_order", columnNames = {"knowledge_id", "chunk_order"}))
public class KnowledgeChunkEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "knowledge_id", nullable = false)
    private UUID knowledgeId;

    @Column(name = "chunk_order", nullable = false)
    private Integer chunkOrder;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata;
}

package com.minh.admin.data.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "conversation_share")
public class ConversationShareEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "share_token", nullable = false, unique = true, length = 255)
    private String shareToken;

    @Column(name = "is_expired", nullable = false)
    private Boolean isExpired = Boolean.FALSE;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "shared_message_ids", columnDefinition = "JSONB")
    private String sharedMessageIds;

    @Column(name = "created_datetime", updatable = false)
    private LocalDateTime createdDatetime;

    @PrePersist
    public void prePersist() {
        this.createdDatetime = LocalDateTime.now();
    }
}

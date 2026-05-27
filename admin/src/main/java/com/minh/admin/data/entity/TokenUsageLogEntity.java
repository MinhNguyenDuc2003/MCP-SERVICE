package com.minh.admin.data.entity;

import com.minh.enumeration.TokenOperation;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "token_usage_log")
public class TokenUsageLogEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", length = 36)
    private String userId;

    @Column(name = "agent_id", nullable = false)
    private UUID agentId;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "provider", nullable = false, length = 32)
    private String provider;

    @Column(name = "model", nullable = false, length = 128)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation", nullable = false, length = 30)
    private TokenOperation operation;

    @Column(name = "tool_name", length = 128)
    private String toolName;

    @Column(name = "prompt_tokens", nullable = false)
    private Long promptTokens = 0L;

    @Column(name = "completion_tokens", nullable = false)
    private Long completionTokens = 0L;

    @Column(name = "total_tokens", nullable = false)
    private Long totalTokens = 0L;

    @Column(name = "correlation_id", length = 128)
    private String correlationId;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "message_id")
    private UUID messageId;

    @Column(name = "job_id")
    private UUID jobId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "usage_date", insertable = false, updatable = false)
    private LocalDate usageDate;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

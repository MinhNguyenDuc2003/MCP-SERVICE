package com.minh.admin.data.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "token_usage_daily")
public class TokenUsageDailyEntity {

    @EmbeddedId
    private TokenUsageDailyId id;

    @Column(name = "prompt_tokens", nullable = false)
    private Long promptTokens = 0L;

    @Column(name = "completion_tokens", nullable = false)
    private Long completionTokens = 0L;

    @Column(name = "total_tokens", nullable = false)
    private Long totalTokens = 0L;

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class TokenUsageDailyId implements Serializable {
        @Column(name = "usage_date")
        private LocalDate usageDate;

        @Column(name = "agent_id")
        private UUID agentId;

        @Column(name = "user_id", length = 36, nullable = false)
        private String userId = "";

        @Column(name = "provider", length = 32)
        private String provider;

        @Column(name = "operation", length = 50)
        private String operation;

        @Column(name = "model", length = 100)
        private String model;
    }
}

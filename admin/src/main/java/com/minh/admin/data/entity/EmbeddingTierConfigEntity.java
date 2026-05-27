package com.minh.admin.data.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "embedding_tier_config")
public class EmbeddingTierConfigEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "tier_name", nullable = false, length = 50, unique = true)
    private String tierName;

    @Column(name = "max_calls_per_interval", nullable = false)
    private Integer maxCallsPerInterval;

    @Column(name = "interval_seconds", nullable = false)
    private Integer intervalSeconds;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries;

    @Column(name = "base_backoff_ms", nullable = false)
    private Integer baseBackoffMs;

    @Column(name = "max_backoff_ms", nullable = false)
    private Integer maxBackoffMs;
}

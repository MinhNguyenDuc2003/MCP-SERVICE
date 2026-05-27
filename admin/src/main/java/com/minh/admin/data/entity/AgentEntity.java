package com.minh.admin.data.entity;

import com.minh.admin.data.entity.base.SoftDeleteEntity;
import com.minh.enumeration.ProviderType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "agent")
public class AgentEntity extends SoftDeleteEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "avatar", columnDefinition = "TEXT")
    private String avatar;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 30)
    private ProviderType provider;

    @Column(name = "base_url", length = 150)
    private String baseUrl;

    @Column(name = "api_key", length = 200)
    private String apiKey;

    @Column(name = "chat_completions_path", length = 50)
    private String chatCompletionsPath;

    @Column(name = "model", nullable = false, length = 100)
    private String model;

    @Column(name = "temperature", precision = 3, scale = 2)
    private BigDecimal temperature;

    @Column(name = "max_tokens")
    private Integer maxTokens;

    @Column(name = "top_p", precision = 3, scale = 2)
    private BigDecimal topP;

    @Column(name = "frequency_penalty", precision = 3, scale = 2)
    private BigDecimal frequencyPenalty;

    @Column(name = "presence_penalty", precision = 3, scale = 2)
    private BigDecimal presencePenalty;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "settings", columnDefinition = "JSONB")
    private String settings;

    @Version
    @Column(name = "agent_version")
    private Integer agentVersion;
}

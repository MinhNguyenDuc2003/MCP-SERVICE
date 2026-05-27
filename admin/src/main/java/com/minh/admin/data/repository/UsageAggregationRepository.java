package com.minh.admin.data.repository;

import com.minh.admin.data.entity.TokenUsageDailyEntity;
import com.minh.admin.usage.aggregate.projection.UsageByAgentProjection;
import com.minh.admin.usage.aggregate.projection.UsageByUserProjection;
import com.minh.admin.usage.aggregate.projection.UsageDailyTimeSeriesProjection;
import com.minh.admin.usage.aggregate.projection.UsageSumProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UsageAggregationRepository extends JpaRepository<TokenUsageDailyEntity, TokenUsageDailyEntity.TokenUsageDailyId> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO mcp_project.token_usage_daily
                (usage_date, agent_id, user_id, provider, operation, model, prompt_tokens, completion_tokens, total_tokens)
            SELECT
                :day,
                t.agent_id,
                COALESCE(t.user_id, ''),
                t.provider,
                CAST(t.operation AS VARCHAR),
                t.model,
                SUM(t.prompt_tokens),
                SUM(t.completion_tokens),
                SUM(t.total_tokens)
            FROM mcp_project.token_usage_log t
            WHERE t.usage_date = :day
            GROUP BY t.agent_id, COALESCE(t.user_id, ''), t.provider, t.operation, t.model
            ON CONFLICT (usage_date, agent_id, user_id, provider, operation, model)
            DO UPDATE SET
                prompt_tokens = EXCLUDED.prompt_tokens,
                completion_tokens = EXCLUDED.completion_tokens,
                total_tokens = EXCLUDED.total_tokens
            """, nativeQuery = true)
    void recomputeDay(@Param("day") LocalDate day);

    @Query(value = """
            SELECT
                COALESCE(SUM(d.total_tokens), 0) AS totalTokens,
                COALESCE(SUM(d.prompt_tokens), 0) AS promptTokens,
                COALESCE(SUM(d.completion_tokens), 0) AS completionTokens
            FROM mcp_project.token_usage_daily d
            WHERE d.usage_date >= :from AND d.usage_date <= :to
            """, nativeQuery = true)
    UsageSumProjection sumUsage(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT
                d.usage_date AS usageDate,
                SUM(d.total_tokens) AS totalTokens,
                SUM(d.prompt_tokens) AS promptTokens,
                SUM(d.completion_tokens) AS completionTokens
            FROM mcp_project.token_usage_daily d
            WHERE d.usage_date >= :from AND d.usage_date <= :to
            GROUP BY d.usage_date
            ORDER BY d.usage_date
            """, nativeQuery = true)
    List<UsageDailyTimeSeriesProjection> aggregateDaily(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT
                d.agent_id AS agentId,
                a.name AS agentName,
                SUM(d.prompt_tokens) AS promptTokens,
                SUM(d.completion_tokens) AS completionTokens,
                SUM(d.total_tokens) AS totalTokens
            FROM mcp_project.token_usage_daily d
            JOIN mcp_project.agent a ON a.id = d.agent_id
            WHERE d.usage_date >= :from AND d.usage_date <= :to
            GROUP BY d.agent_id, a.name
            ORDER BY SUM(d.total_tokens) DESC
            """, nativeQuery = true)
    List<UsageByAgentProjection> aggregateByAgent(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT
                d.user_id AS userId,
                NULL AS userName,
                SUM(d.prompt_tokens) AS promptTokens,
                SUM(d.completion_tokens) AS completionTokens,
                SUM(d.total_tokens) AS totalTokens
            FROM mcp_project.token_usage_daily d
            WHERE d.usage_date >= :from AND d.usage_date <= :to
            GROUP BY d.user_id
            ORDER BY SUM(d.total_tokens) DESC
            """, nativeQuery = true)
    List<UsageByUserProjection> aggregateByUser(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = "SELECT MAX(d.usage_date) FROM mcp_project.token_usage_daily d", nativeQuery = true)
    LocalDate findLatestAggregatedDate();
}

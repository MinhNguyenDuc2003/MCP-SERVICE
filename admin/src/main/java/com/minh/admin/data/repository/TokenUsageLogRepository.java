package com.minh.admin.data.repository;

import com.minh.admin.data.entity.TokenUsageLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TokenUsageLogRepository extends JpaRepository<TokenUsageLogEntity, UUID> {

    @Query("""
            SELECT t FROM TokenUsageLogEntity t
            WHERE (:agentId IS NULL OR t.agentId = :agentId)
              AND (:userId IS NULL OR t.userId = :userId)
              AND t.usageDate >= :fromDate
              AND t.usageDate <= :toDate
            ORDER BY t.createdAt DESC
            """)
    Page<TokenUsageLogEntity> getPaging(Pageable pageable,
                                         @Param("agentId") UUID agentId,
                                         @Param("userId") String userId,
                                         @Param("fromDate") LocalDate fromDate,
                                         @Param("toDate") LocalDate toDate);

    @Query(value = """
            SELECT COALESCE(SUM(total_tokens), 0)
            FROM mcp_project.token_usage_log
            WHERE user_id = :userId AND usage_date = :date
            """, nativeQuery = true)
    Long sumTotalTokensByUserAndDate(@Param("userId") String userId, @Param("date") LocalDate date);
}

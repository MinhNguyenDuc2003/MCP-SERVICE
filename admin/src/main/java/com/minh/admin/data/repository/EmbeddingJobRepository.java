package com.minh.admin.data.repository;

import com.minh.admin.data.entity.EmbeddingJobEntity;
import com.minh.enumeration.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmbeddingJobRepository extends JpaRepository<EmbeddingJobEntity, UUID> {

    List<EmbeddingJobEntity> findAllByAgentKnowledgeId(UUID knowledgeId);

    long countByAgentKnowledgeIdAndStatus(UUID knowledgeId, JobStatus status);

    long countByAgentKnowledgeId(UUID knowledgeId);

    List<EmbeddingJobEntity> findAllByStatusAndNextAttemptAtBefore(JobStatus status, LocalDateTime now);

    List<EmbeddingJobEntity> findAllByStatus(JobStatus status);

    @Query("""
            SELECT j FROM EmbeddingJobEntity j
            WHERE j.status = :status
              AND (j.nextAttemptAt IS NULL OR j.nextAttemptAt <= :now)
            ORDER BY j.createdDatetime ASC
            LIMIT :limit
            """)
    List<EmbeddingJobEntity> findPendingJobsReady(@Param("status") JobStatus status,
                                                   @Param("now") LocalDateTime now,
                                                   @Param("limit") int limit);
}

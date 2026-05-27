package com.minh.admin.data.repository;

import com.minh.admin.data.entity.IngestionJobEntity;
import com.minh.enumeration.JobStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IngestionJobRepository extends JpaRepository<IngestionJobEntity, UUID> {

    Optional<IngestionJobEntity> findFirstByAgentKnowledgeIdAndStatusIn(UUID knowledgeId, List<JobStatus> statuses);

    List<IngestionJobEntity> findAllByStatusAndAttemptsLessThan(JobStatus status, Short maxAttempts);

    List<IngestionJobEntity> findAllByStatus(JobStatus status);

    @Query("""
            SELECT j FROM IngestionJobEntity j
            WHERE j.status = :status
            ORDER BY j.createdDatetime ASC
            """)
    List<IngestionJobEntity> findNextPending(@Param("status") JobStatus status, Pageable pageable);
}

package com.minh.admin.data.repository;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.enumeration.KnowledgeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentKnowledgeRepository extends JpaRepository<AgentKnowledgeEntity, UUID> {

    Optional<AgentKnowledgeEntity> findByIdAndAgentIdAndDeletedAtIsNull(UUID id, UUID agentId);

    boolean existsByAgentIdAndSourceUriAndDeletedAtIsNull(UUID agentId, String sourceUri);

    boolean existsByAgentIdAndChecksumSha256AndDeletedAtIsNull(UUID agentId, String checksum);

    boolean existsByStorageKeyAndDeletedAtIsNull(String storageKey);

    List<AgentKnowledgeEntity> findAllByAgentIdAndDeletedAtIsNull(UUID agentId);

    List<AgentKnowledgeEntity> findAllByStatusAndDeletedAtIsNull(KnowledgeStatus status);

    @Query("""
            SELECT ak FROM AgentKnowledgeEntity ak
            WHERE ak.agentId = :agentId AND ak.deletedAt IS NULL
              AND (:search IS NULL OR :search = '' OR LOWER(ak.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<AgentKnowledgeEntity> getPaging(Pageable pageable,
                                          @Param("agentId") UUID agentId,
                                          @Param("search") String search);

    long countByAgentIdAndDeletedAtIsNull(UUID agentId);

    List<AgentKnowledgeEntity> findAllByAgentIdAndStatusAndDeletedAtIsNull(UUID agentId, KnowledgeStatus status);

    @Query("""
            SELECT ak.name FROM AgentKnowledgeEntity ak
            WHERE ak.agentId = :agentId
              AND ak.deletedAt IS NULL
              AND ak.name LIKE :prefix%
            """)
    List<String> findNamesByAgentIdAndNamePrefix(@Param("agentId") UUID agentId,
                                                  @Param("prefix") String prefix);

    @Query("""
            SELECT ak.id FROM AgentKnowledgeEntity ak
            WHERE ak.agentId = :agentId
              AND ak.deletedAt IS NULL
              AND ak.status = com.minh.enumeration.KnowledgeStatus.READY
            """)
    List<UUID> findAllActiveKnowledgeIdsByAgentId(@Param("agentId") UUID agentId);
}

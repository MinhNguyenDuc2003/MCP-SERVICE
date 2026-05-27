package com.minh.admin.data.repository;

import com.minh.admin.data.entity.KnowledgeChunkEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunkEntity, UUID> {

    List<KnowledgeChunkEntity> findAllByKnowledgeIdOrderByChunkOrderAsc(UUID knowledgeId);

    Page<KnowledgeChunkEntity> findAllByKnowledgeId(UUID knowledgeId, Pageable pageable);

    long countByKnowledgeId(UUID knowledgeId);

    void deleteAllByKnowledgeId(UUID knowledgeId);

    @Query("SELECT MAX(c.chunkOrder) FROM KnowledgeChunkEntity c WHERE c.knowledgeId = :knowledgeId")
    Integer findMaxChunkOrderByKnowledgeId(@Param("knowledgeId") UUID knowledgeId);
}

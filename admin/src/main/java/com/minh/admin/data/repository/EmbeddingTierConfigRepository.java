package com.minh.admin.data.repository;

import com.minh.admin.data.entity.EmbeddingTierConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmbeddingTierConfigRepository extends JpaRepository<EmbeddingTierConfigEntity, Integer> {
    Optional<EmbeddingTierConfigEntity> findByTierName(String tierName);
}

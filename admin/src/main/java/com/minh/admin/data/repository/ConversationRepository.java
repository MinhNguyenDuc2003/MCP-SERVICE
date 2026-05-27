package com.minh.admin.data.repository;

import com.minh.admin.data.entity.ConversationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<ConversationEntity, UUID> {

    Optional<ConversationEntity> findByIdAndCreatedBy(UUID id, String createdBy);

    @Query("""
            SELECT c FROM ConversationEntity c
            WHERE c.createdBy = :userId
              AND (:search IS NULL OR :search = '' OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY c.createdDate DESC
            """)
    Page<ConversationEntity> getPagingByUser(Pageable pageable,
                                              @Param("userId") String userId,
                                              @Param("search") String search);
}

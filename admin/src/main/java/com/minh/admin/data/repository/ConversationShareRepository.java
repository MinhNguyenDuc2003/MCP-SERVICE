package com.minh.admin.data.repository;

import com.minh.admin.data.entity.ConversationShareEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationShareRepository extends JpaRepository<ConversationShareEntity, UUID> {

    Optional<ConversationShareEntity> findByShareToken(String shareToken);

    Optional<ConversationShareEntity> findByConversationId(UUID conversationId);
}

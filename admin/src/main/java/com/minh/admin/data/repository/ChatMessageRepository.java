package com.minh.admin.data.repository;

import com.minh.admin.data.entity.ChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, UUID> {

    List<ChatMessageEntity> findAllByConversationIdOrderByCreatedDateAsc(UUID conversationId);

    Optional<ChatMessageEntity> findByIdAndConversationId(UUID id, UUID conversationId);
}

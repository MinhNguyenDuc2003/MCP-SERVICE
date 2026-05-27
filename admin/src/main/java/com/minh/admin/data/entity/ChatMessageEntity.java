package com.minh.admin.data.entity;

import com.minh.admin.data.entity.base.BaseEntity;
import com.minh.enumeration.ChatMessageType;
import com.minh.enumeration.MessageReaction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "chat_message")
public class ChatMessageEntity extends BaseEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ChatMessageType type;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction", nullable = false, length = 20)
    private MessageReaction reaction = MessageReaction.NONE;
}

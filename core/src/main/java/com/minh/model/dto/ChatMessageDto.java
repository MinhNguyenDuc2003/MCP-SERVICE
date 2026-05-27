package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.minh.enumeration.ChatMessageType;
import com.minh.enumeration.MessageReaction;
import lombok.*;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class ChatMessageDto extends BaseDto {

    private UUID id;
    private UUID conversationId;
    private ChatMessageType type;
    private String content;
    private MessageReaction reaction;
    private String createdByUserId;
}

package com.minh.admin.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class ConversationShareVo {

    private UUID id;
    private UUID conversationId;
    private String shareToken;
    private Boolean isExpired;
    private LocalDateTime expiresAt;
    private List<String> sharedMessageIds;
    private LocalDateTime createdDatetime;

    private List<ChatMessageVo> sharedMessages;
}

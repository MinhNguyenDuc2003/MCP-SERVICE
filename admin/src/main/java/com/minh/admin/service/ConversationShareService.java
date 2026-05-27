package com.minh.admin.service;

import com.minh.admin.data.vo.ConversationShareVo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ConversationShareService {

    ConversationShareVo createShare(UUID conversationId, List<UUID> messageIds, LocalDateTime expiresAt);

    ConversationShareVo getByToken(String shareToken);
}

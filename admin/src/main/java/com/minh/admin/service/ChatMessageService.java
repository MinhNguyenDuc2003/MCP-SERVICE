package com.minh.admin.service;

import com.minh.admin.data.vo.ChatMessageVo;
import com.minh.enumeration.MessageReaction;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ChatMessageService {

    SseEmitter sendMessage(UUID conversationId, UUID agentId, String content, List<MultipartFile> files);

    List<ChatMessageVo> listMessages(UUID conversationId);

    ChatMessageVo updateReaction(UUID conversationId, UUID messageId, MessageReaction reaction);
}

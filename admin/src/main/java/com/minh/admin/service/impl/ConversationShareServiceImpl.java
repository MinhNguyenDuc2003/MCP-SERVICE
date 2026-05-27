package com.minh.admin.service.impl;

import com.minh.admin.data.entity.ChatMessageEntity;
import com.minh.admin.data.entity.ConversationShareEntity;
import com.minh.admin.data.mapper.ChatMessageMapper;
import com.minh.admin.data.repository.ChatMessageRepository;
import com.minh.admin.data.repository.ConversationRepository;
import com.minh.admin.data.repository.ConversationShareRepository;
import com.minh.admin.data.vo.ConversationShareVo;
import com.minh.admin.service.ConversationShareService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import com.minh.utils.UaaContextHolder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConversationShareServiceImpl extends BaseService implements ConversationShareService {

    private final ConversationRepository conversationRepository;
    private final ConversationShareRepository shareRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatMessageMapper chatMessageMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConversationShareVo createShare(UUID conversationId, List<UUID> messageIds, LocalDateTime expiresAt) {
        String userId = UaaContextHolder.getUsername();
        conversationRepository.findByIdAndCreatedBy(conversationId, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));

        ConversationShareEntity entity = shareRepository.findByConversationId(conversationId)
                .orElse(new ConversationShareEntity());

        entity.setConversationId(conversationId);
        entity.setShareToken(UUID.randomUUID().toString().replace("-", ""));
        entity.setIsExpired(false);
        entity.setExpiresAt(expiresAt);
        try {
            entity.setSharedMessageIds(objectMapper.writeValueAsString(
                    messageIds.stream().map(UUID::toString).collect(Collectors.toList())));
        } catch (JsonProcessingException e) {
            entity.setSharedMessageIds("[]");
        }
        ConversationShareEntity saved = shareRepository.save(entity);
        return toVo(saved);
    }

    @Override
    public ConversationShareVo getByToken(String shareToken) {
        ConversationShareEntity entity = shareRepository.findByShareToken(shareToken)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.SHARE_TOKEN_NOT_FOUND));

        if (Boolean.TRUE.equals(entity.getIsExpired()) ||
                (entity.getExpiresAt() != null && entity.getExpiresAt().isBefore(LocalDateTime.now()))) {
            throw new BusinessException(CoreMessageCode.SHARE_TOKEN_EXPIRED);
        }

        ConversationShareVo vo = toVo(entity);
        List<UUID> ids = parseMessageIds(entity.getSharedMessageIds());
        List<ChatMessageEntity> messages = chatMessageRepository
                .findAllByConversationIdOrderByCreatedDateAsc(entity.getConversationId())
                .stream()
                .filter(m -> ids.contains(m.getId()))
                .collect(Collectors.toList());
        vo.setSharedMessages(chatMessageMapper.entitiesToVos(messages));
        return vo;
    }

    private ConversationShareVo toVo(ConversationShareEntity entity) {
        ConversationShareVo vo = new ConversationShareVo();
        vo.setId(entity.getId());
        vo.setConversationId(entity.getConversationId());
        vo.setShareToken(entity.getShareToken());
        vo.setIsExpired(entity.getIsExpired());
        vo.setExpiresAt(entity.getExpiresAt());
        vo.setCreatedDatetime(entity.getCreatedDatetime());
        vo.setSharedMessageIds(parseMessageIds(entity.getSharedMessageIds())
                .stream().map(UUID::toString).collect(Collectors.toList()));
        return vo;
    }

    private List<UUID> parseMessageIds(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            List<String> ids = objectMapper.readValue(json, new TypeReference<>() {});
            return ids.stream().map(UUID::fromString).collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }
}

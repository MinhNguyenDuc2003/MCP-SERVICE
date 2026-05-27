package com.minh.admin.service.impl;

import com.minh.admin.data.entity.ConversationEntity;
import com.minh.admin.data.mapper.ChatMessageMapper;
import com.minh.admin.data.mapper.ConversationMapper;
import com.minh.admin.data.repository.ChatMessageRepository;
import com.minh.admin.data.repository.ConversationRepository;
import com.minh.admin.data.vo.ConversationVo;
import com.minh.admin.model.filter.ConversationFilter;
import com.minh.admin.service.ConversationService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import com.minh.utils.UaaContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConversationServiceImpl extends BaseService implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ConversationMapper conversationMapper;
    private final ChatMessageMapper chatMessageMapper;

    @Override
    public Page<ConversationVo> getPaging(ConversationFilter filter) {
        String userId = UaaContextHolder.getUsername();
        return conversationRepository.getPagingByUser(filter.getPageable(), userId, filter.getSearch())
                .map(conversationMapper::entityToVo);
    }

    @Override
    public ConversationVo getOne(UUID id) {
        String userId = UaaContextHolder.getUsername();
        ConversationEntity entity = conversationRepository.findByIdAndCreatedBy(id, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));
        ConversationVo vo = conversationMapper.entityToVo(entity);
        vo.setMessages(chatMessageMapper.entitiesToVos(
                chatMessageRepository.findAllByConversationIdOrderByCreatedDateAsc(id)));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConversationVo create(String title) {
        ConversationEntity entity = new ConversationEntity();
        entity.setTitle(title);
        return conversationMapper.entityToVo(conversationRepository.save(entity));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConversationVo update(UUID id, String title) {
        String userId = UaaContextHolder.getUsername();
        ConversationEntity entity = conversationRepository.findByIdAndCreatedBy(id, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));
        entity.setTitle(title);
        return conversationMapper.entityToVo(conversationRepository.save(entity));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(UUID id) {
        String userId = UaaContextHolder.getUsername();
        ConversationEntity entity = conversationRepository.findByIdAndCreatedBy(id, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));
        entity.setActive(false);
        conversationRepository.save(entity);
    }
}

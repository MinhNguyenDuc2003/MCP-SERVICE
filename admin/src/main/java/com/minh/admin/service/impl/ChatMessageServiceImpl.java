package com.minh.admin.service.impl;

import com.minh.admin.advisor.CallAdvisorRegistry;
import com.minh.admin.component.ToolExecutionFacade;
import com.minh.admin.data.entity.ChatMessageEntity;
import com.minh.admin.data.entity.ConversationEntity;
import com.minh.admin.data.mapper.ChatMessageMapper;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.repository.ChatMessageRepository;
import com.minh.admin.data.repository.ConversationRepository;
import com.minh.admin.data.vo.ChatMessageVo;
import com.minh.admin.service.ChatMessageService;
import com.minh.admin.service.DynamicChatModelService;
import com.minh.admin.token.accounting.LlmAccountingContext;
import com.minh.admin.token.accounting.TokenAccountingFacade;
import com.minh.admin.utils.Constant;
import com.minh.constants.CoreMessageCode;
import com.minh.enumeration.ChatMessageType;
import com.minh.enumeration.MessageReaction;
import com.minh.enumeration.TokenOperation;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import com.minh.utils.UaaContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatMessageServiceImpl extends BaseService implements ChatMessageService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AgentRepository agentRepository;
    private final ChatMessageMapper chatMessageMapper;
    private final ToolExecutionFacade toolFacade;
    private final DynamicChatModelService dynamicChatModelService;
    private final CallAdvisorRegistry callAdvisorRegistry;
    private final TokenAccountingFacade tokenFacade;

    @Override
    public SseEmitter sendMessage(UUID conversationId, UUID agentId, String content, List<MultipartFile> files) {
        String userId = UaaContextHolder.getUsername();
        ConversationEntity conversation = conversationRepository.findByIdAndCreatedBy(conversationId, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));

        ChatMessageEntity question = new ChatMessageEntity();
        question.setConversationId(conversationId);
        question.setType(ChatMessageType.QUESTION);
        question.setContent(content);
        chatMessageRepository.save(question);

        String model = dynamicChatModelService.getAgentConfig(agentId).getModel();
        String correlationId = UUID.randomUUID().toString();
        int estimatedInputTokens = tokenFacade.estimateInput(model, content, List.of(), null);
        tokenFacade.assertInputBudget(userId, TokenOperation.CHAT, estimatedInputTokens);

        SseEmitter emitter = new SseEmitter(180_000L);
        emitter.onCompletion(() -> log.debug("SSE completed for conversation {}", conversationId));
        emitter.onTimeout(() -> log.warn("SSE timeout for conversation {}", conversationId));

        Thread.startVirtualThread(() -> {
            StringBuilder answer = new StringBuilder();
            List<ChatResponse> allResponses = new ArrayList<>();
            try {
                ChatClient chatClient = ChatClient.builder(dynamicChatModelService.getChatModel(agentId)).build();
                List<Advisor> advisors = new ArrayList<>(callAdvisorRegistry.resolveForAgent(agentId));

                Iterable<ChatClientResponse> events = chatClient.prompt()
                        .advisors(advisors)
                        .system(Constant.SYSTEM_PROMPT + "\n" + Constant.SEARCH_TOOL_INSTRUCTION)
                        .toolCallbacks(toolFacade.createToolCallbacks(userId, agentId, correlationId))
                        .user(u -> attachUserInput(u, content, files))
                        .stream()
                        .chatClientResponse()
                        .toIterable();

                for (ChatClientResponse event : events) {
                    ChatResponse chatResponse = event.chatResponse();
                    if (chatResponse == null) continue;
                    allResponses.add(chatResponse);
                    if (chatResponse.getResult() != null) {
                        String text = chatResponse.getResult().getOutput().getText();
                        if (text != null && !text.isBlank()) {
                            answer.append(text);
                            emitter.send(SseEmitter.event().data(text));
                        }
                    }
                }
                emitter.complete();
            } catch (IOException e) {
                log.error("SSE error for conversation {}: {}", conversationId, e.getMessage());
                emitter.completeWithError(e);
            } catch (Exception e) {
                log.error("Chat error for conversation {}: {}", conversationId, e.getMessage());
                try { emitter.completeWithError(e); } catch (Exception ignored) {}
            } finally {
                ChatMessageEntity answerMsg = new ChatMessageEntity();
                answerMsg.setConversationId(conversationId);
                answerMsg.setType(ChatMessageType.ANSWER);
                answerMsg.setContent(answer.toString());
                chatMessageRepository.save(answerMsg);

                if (conversation.getTitle() == null) {
                    conversation.setTitle(content.length() > 80 ? content.substring(0, 80) + "..." : content);
                    conversationRepository.save(conversation);
                }

                if (allResponses.isEmpty()) {
                    log.warn("Chat completed without ChatResponse. correlationId={}, agentId={}, userId={}",
                            correlationId, agentId, userId);
                }
                ChatResponse lastResponse = allResponses.isEmpty()
                        ? ChatResponse.builder().build()
                        : allResponses.get(allResponses.size() - 1);

                tokenFacade.recordWithFallback(
                        new LlmAccountingContext(
                                userId, agentId, TokenOperation.CHAT, model,
                                content, answer.toString(), estimatedInputTokens, correlationId
                        ),
                        lastResponse
                );
            }
        });
        return emitter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageVo> listMessages(UUID conversationId) {
        return chatMessageMapper.entitiesToVos(
                chatMessageRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVo updateReaction(UUID conversationId, UUID messageId, MessageReaction reaction) {
        String userId = UaaContextHolder.getUsername();
        conversationRepository.findByIdAndCreatedBy(conversationId, userId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.CONVERSATION_NOT_FOUND));
        ChatMessageEntity message = chatMessageRepository.findByIdAndConversationId(messageId, conversationId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.MESSAGE_NOT_FOUND));
        if (message.getType() != ChatMessageType.ANSWER) {
            throw new BusinessException(CoreMessageCode.REACTION_ONLY_FOR_ANSWER);
        }
        message.setReaction(reaction);
        return chatMessageMapper.entityToVo(chatMessageRepository.save(message));
    }

    private void attachUserInput(ChatClient.PromptUserSpec u, String text, List<MultipartFile> files) {
        u.text(text);
        if (files == null) return;
        files.stream()
                .filter(file -> !file.isEmpty())
                .forEach(file -> {
                    try {
                        var mime = MimeTypeUtils.parseMimeType(
                                file.getContentType() != null ? file.getContentType() : Constant.PNG_CONTENT_TYPE
                        );
                        u.media(mime, new InputStreamResource(file.getInputStream()));
                    } catch (Exception e) {
                        log.warn("Failed to read file {}: {}", file.getOriginalFilename(), e.getMessage());
                    }
                });
    }
}

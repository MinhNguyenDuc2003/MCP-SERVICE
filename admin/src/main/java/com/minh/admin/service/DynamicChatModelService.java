package com.minh.admin.service;

import com.minh.admin.chat.ChatModelOrchestrator;
import com.minh.admin.data.entity.AgentEntity;
import com.minh.admin.data.mapper.AgentMapper;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.vo.AgentVo;
import com.minh.admin.model.ChatModelConfig;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.AbstractMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class DynamicChatModelService {

    private final ChatModelOrchestrator chatModelOrchestrator;
    private final AgentRepository agentRepository;
    private final AgentMapper agentMapper;

    private final ConcurrentHashMap<UUID, Map.Entry<ChatModel, AgentVo>> cache = new ConcurrentHashMap<>();

    public ChatModel getChatModel(UUID agentId) {
        return cache.computeIfAbsent(agentId, this::create).getKey();
    }

    public AgentVo getAgentConfig(UUID agentId) {
        return cache.computeIfAbsent(agentId, this::create).getValue();
    }

    public void reload(UUID agentId) {
        cache.compute(agentId, (id, existing) -> create(id));
    }

    private Map.Entry<ChatModel, AgentVo> create(UUID agentId) {
        AgentEntity agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new EntityNotFoundException("Agent " + agentId + " not found"));

        ChatModelConfig config = ChatModelConfig.builder()
                .providerType(agent.getProvider())
                .apiKey(agent.getApiKey())
                .baseUrl(agent.getBaseUrl())
                .modelName(agent.getModel())
                .chatCompletionsPath(agent.getChatCompletionsPath())
                .temperature(agent.getTemperature() != null ? agent.getTemperature().floatValue() : null)
                .topP(agent.getTopP() != null ? agent.getTopP().floatValue() : null)
                .maxTokens(agent.getMaxTokens())
                .frequencyPenalty(agent.getFrequencyPenalty() != null ? agent.getFrequencyPenalty().floatValue() : null)
                .presencePenalty(agent.getPresencePenalty() != null ? agent.getPresencePenalty().floatValue() : null)
                .build();

        ChatModel chatModel = chatModelOrchestrator.createChatModel(config);
        AgentVo agentVo = agentMapper.entityToVo(agent);

        return new AbstractMap.SimpleEntry<>(chatModel, agentVo);
    }
}

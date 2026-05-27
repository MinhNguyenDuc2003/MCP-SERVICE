package com.minh.admin.embedding.accounting;

import com.minh.admin.data.entity.AgentEntity;
import com.minh.admin.data.entity.EmbeddingTierConfigEntity;
import com.minh.admin.data.repository.AgentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EmbeddingTierResolver {

    private static final String DEFAULT_TIER = "free";

    private final AgentRepository agentRepo;
    private final EmbeddingTierConfigCacheService tierCache;
    private final ObjectMapper objectMapper;

    public TierResolution resolve(UUID agentId) {
        AgentEntity agent = agentRepo.findById(agentId).orElseThrow();
        String tier = DEFAULT_TIER;

        if (agent.getSettings() != null) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> settings = objectMapper.readValue(agent.getSettings(), Map.class);
                Object tierVal = settings.get("tier");
                if (tierVal != null) tier = tierVal.toString().toLowerCase();
            } catch (Exception ignored) {}
        }

        EmbeddingTierConfigEntity config = tierCache.get(tier);
        return new TierResolution(tier, config);
    }

    public record TierResolution(String tier, EmbeddingTierConfigEntity config) {}
}

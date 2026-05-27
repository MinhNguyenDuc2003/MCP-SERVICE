package com.minh.admin.embedding.accounting;

import com.minh.admin.data.entity.EmbeddingTierConfigEntity;
import com.minh.admin.data.repository.EmbeddingTierConfigRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingTierConfigCacheService {

    private final EmbeddingTierConfigRepository repo;
    private final ConcurrentHashMap<String, EmbeddingTierConfigEntity> cache = new ConcurrentHashMap<>();

    @PostConstruct
    @Scheduled(fixedDelay = 10_000)
    public void refreshAll() {
        repo.findAll().forEach(config -> cache.put(config.getTierName().toLowerCase(), config));
        log.debug("Loaded embedding tier configs: {}", cache.keySet());
    }

    public EmbeddingTierConfigEntity get(String tier) {
        EmbeddingTierConfigEntity config = cache.get(tier.toLowerCase());
        if (config == null) config = cache.get("free");
        if (config == null) throw new IllegalStateException(
                "No tier config for '" + tier + "' and no 'free' default");
        return config;
    }
}

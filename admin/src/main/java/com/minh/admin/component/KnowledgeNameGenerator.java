package com.minh.admin.component;

import com.minh.admin.data.repository.AgentKnowledgeRepository;
import com.minh.admin.dto.request.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class KnowledgeNameGenerator {

    private final AgentKnowledgeRepository repo;

    public String generate(UUID agentId, AgentKnowledgeRequestDto request) {
        String base;
        if (request instanceof DatabaseKnowledgeRequestDto db) {
            base = "DB: " + db.getDbHost() + ":" + db.getDbPort();
        } else if (request instanceof ApiKnowledgeRequestDto api) {
            URI uri = URI.create(api.getApiUrl());
            String path = uri.getPath() == null || uri.getPath().isBlank() ? "/" : uri.getPath();
            base = "API: " + api.getApiMethod().toUpperCase() + " " + path;
        } else if (request instanceof UrlKnowledgeRequestDto url) {
            URI uri = URI.create(url.getUrl());
            String host = uri.getHost();
            String path = uri.getPath();
            base = (path != null && !path.isBlank()) ? host + path : host;
        } else if (request instanceof SitemapKnowledgeRequestDto sitemap) {
            base = "Sitemap: " + URI.create(sitemap.getSitemapUrl()).getHost();
        } else {
            base = "Inline Content";
        }
        return uniquify(agentId, base);
    }

    public String generateForFile(UUID agentId, String originalFileName) {
        return uniquify(agentId, originalFileName);
    }

    private String uniquify(UUID agentId, String base) {
        List<String> existing = repo.findNamesByAgentIdAndNamePrefix(agentId, base);
        if (existing.isEmpty()) return base;

        Pattern suffixPattern = Pattern.compile("\\((\\d+)\\)$");
        int maxIndex = existing.stream()
                .map(name -> {
                    Matcher m = suffixPattern.matcher(name);
                    return m.find() ? Integer.parseInt(m.group(1)) : 0;
                })
                .max(Integer::compareTo)
                .orElse(0);

        return base + " (" + (maxIndex + 1) + ")";
    }
}

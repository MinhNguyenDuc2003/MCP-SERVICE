package com.minh.admin.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minh.admin.data.entity.ToolEntity;
import com.minh.admin.data.mapper.ToolMapper;
import com.minh.admin.data.repository.ToolRepository;
import com.minh.admin.data.vo.ToolVo;
import com.minh.admin.dto.request.AuthenticationRequestDto;
import com.minh.admin.dto.request.ToolRequestDto;
import com.minh.admin.model.AuthType;
import com.minh.admin.model.filter.ToolFilter;
import com.minh.admin.service.ToolService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.spec.McpError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.http.HttpRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ToolServiceImpl extends BaseService implements ToolService {

    private final ToolRepository toolRepository;
    private final ToolMapper toolMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Page<ToolVo> getPaging(ToolFilter filter) {
        return toolRepository.getPaging(filter.getPageable(), filter.getSearch())
                .map(toolMapper::entityToVo);
    }

    @Override
    public List<ToolVo> getActiveTools() {
        return toolMapper.entitiesToVos(toolRepository.findAllByActiveIsTrueAndDeletedAtIsNull());
    }

    @Override
    public ToolVo getOne(UUID id) {
        ToolEntity entity = toolRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.TOOL_NOT_FOUND));
        return toolMapper.entityToVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToolVo create(ToolVo toolVo) {
        if (toolRepository.existsByNameIgnoreCaseAndDeletedAtIsNull(toolVo.getName())) {
            throw new BusinessException(CoreMessageCode.TOOL_NAME_ALREADY_EXIST);
        }
        ToolEntity entity = toolMapper.toEntity(toolVo);
        entity.setId(null);
        return toolMapper.entityToVo(toolRepository.save(entity));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToolVo update(UUID id, ToolVo toolVo) {
        ToolEntity existing = toolRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.TOOL_NOT_FOUND));
        if (toolRepository.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(toolVo.getName(), id)) {
            throw new BusinessException(CoreMessageCode.TOOL_NAME_ALREADY_EXIST);
        }
        ToolEntity toUpdate = toolMapper.toEntity(toolVo);
        toUpdate.setId(existing.getId());
        toUpdate.setCreatedBy(existing.getCreatedBy());
        toUpdate.setCreatedDate(existing.getCreatedDate());
        return toolMapper.entityToVo(toolRepository.save(toUpdate));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(UUID id) {
        ToolEntity entity = toolRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.TOOL_NOT_FOUND));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActive(false);
        toolRepository.save(entity);
    }

    @Override
    public List<ToolCallback> loadExternalToolCallbacks() {
        List<ToolEntity> externalTools = toolRepository.findActiveExternalTools();
        List<ToolCallback> callbacks = new ArrayList<>();

        for (ToolEntity tool : externalTools) {
            Map<String, Object> config;
            try {
                config = objectMapper.readValue(tool.getConnectionConfig(), new TypeReference<>() {});
            } catch (Exception e) {
                log.warn("Failed to parse connection config for tool {}: {}", tool.getId(), e.getMessage());
                continue;
            }

            if (!"SSE".equals(config.get("transportType"))) continue;

            String endpoint = (String) config.get("endpoint");
            AuthenticationRequestDto auth = parseAuthorization(config.get("authorization"));

            try {
                callbacks.addAll(initializeToolCallbacks(tool.getBaseUrl(), endpoint, auth));
            } catch (McpError e) {
                log.error("Failed to load MCP tool from {}: {}", tool.getBaseUrl(), e.getMessage());
            } catch (Exception e) {
                log.warn("Skipping tool {} due to connection error: {}", tool.getId(), e.getMessage());
            }
        }

        return callbacks;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(ToolRequestDto request) {
        List<ToolCallback> toolCallbacks;
        try {
            toolCallbacks = initializeToolCallbacks(request.getBaseUrl(), request.getEndpoint(), request.getAuthorization());
        } catch (McpError e) {
            log.error("MCP verification failed: {}", e.getMessage());
            throw new BusinessException(CoreMessageCode.TOOL_VERIFICATION_FAILED);
        }
        insertTools(toolCallbacks, request);
    }

    public void insertTools(List<ToolCallback> toolCallbacks, ToolRequestDto request) {
        if (toolCallbacks.isEmpty()) return;

        List<ToolEntity> allTools = toolRepository.findAll();

        for (ToolCallback toolCallback : toolCallbacks) {
            String toolName = toolCallback.getToolDefinition().name();

            List<ToolEntity> inactiveMatches = allTools.stream()
                    .filter(t -> toolName.equals(t.getName()) && Boolean.FALSE.equals(t.getActive()))
                    .toList();

            if (!inactiveMatches.isEmpty()) {
                inactiveMatches.forEach(t -> t.setActive(true));
                toolRepository.saveAll(inactiveMatches);
                continue;
            }

            Map<String, Object> definition;
            try {
                definition = objectMapper.readValue(toolCallback.getToolDefinition().inputSchema(), new TypeReference<>() {});
            } catch (Exception e) {
                log.warn("Failed to parse schema for tool {}: {}", toolName, e.getMessage());
                continue;
            }

            Map<String, Object> connectionConfig = new HashMap<>();
            connectionConfig.put("transportType", request.getTransportType());
            connectionConfig.put("endpoint", request.getEndpoint());
            if (request.getAuthorization() != null) {
                connectionConfig.put("authorization", objectMapper.convertValue(request.getAuthorization(), new TypeReference<Map<String, Object>>() {}));
            }

            ToolEntity entity = new ToolEntity();
            entity.setName(toolName);
            entity.setType("MCP");
            entity.setBaseUrl(request.getBaseUrl());
            entity.setDescription(toolCallback.getToolDefinition().description());
            try {
                entity.setDefinition(objectMapper.writeValueAsString(definition));
                entity.setConnectionConfig(objectMapper.writeValueAsString(connectionConfig));
            } catch (Exception e) {
                log.warn("Failed to serialize tool data for {}: {}", toolName, e.getMessage());
            }
            toolRepository.save(entity);
        }
    }

    private List<ToolCallback> initializeToolCallbacks(String baseUrl, String endpoint, AuthenticationRequestDto auth) {
        McpClientTransport transport = buildHttpClientTransport(baseUrl, endpoint, auth);
        McpSyncClient mcpClient = McpClient.sync(transport).build();
        mcpClient.initialize();
        return SyncMcpToolCallbackProvider.syncToolCallbacks(List.of(mcpClient));
    }

    private McpClientTransport buildHttpClientTransport(String baseUrl, String endpoint, AuthenticationRequestDto auth) {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .header("content-type", "application/json")
                .header("accept", "text/event-stream");

        if (auth != null && auth.getType() != null && auth.getToken() != null) {
            switch (auth.getType()) {
                case BEARER -> requestBuilder.header("Authorization", "Bearer " + auth.getToken());
                case API_KEY -> requestBuilder.header("X-API-Key", auth.getToken());
                case BASIC -> requestBuilder.header("Authorization", "Basic " + auth.getToken());
                default -> {}
            }
        }

        return HttpClientSseClientTransport.builder(baseUrl)
                .sseEndpoint(endpoint != null ? endpoint : "/sse")
                .requestBuilder(requestBuilder)
                .build();
    }

    @SuppressWarnings("unchecked")
    private AuthenticationRequestDto parseAuthorization(Object authObj) {
        AuthenticationRequestDto auth = new AuthenticationRequestDto();
        if (!(authObj instanceof Map<?, ?> authMap)) return auth;

        Object typeVal = authMap.get("type");
        if (typeVal != null) {
            try { auth.setType(AuthType.valueOf(typeVal.toString())); } catch (IllegalArgumentException ignored) {}
        }
        Object tokenVal = authMap.get("token");
        if (tokenVal != null) auth.setToken(tokenVal.toString());
        Object headerVal = authMap.get("headerName");
        if (headerVal != null) auth.setHeaderName(headerVal.toString());
        return auth;
    }
}

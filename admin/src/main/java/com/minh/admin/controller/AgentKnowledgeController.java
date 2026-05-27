package com.minh.admin.controller;

import com.minh.admin.data.vo.AgentKnowledgeVo;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.model.filter.AgentKnowledgeFilter;
import com.minh.admin.service.AgentKnowledgeService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Agent Knowledge Management")
@RestController
@RequiredArgsConstructor
public class AgentKnowledgeController {

    private final AgentKnowledgeService knowledgeService;

    @PostMapping(EndPoint.Agent.AGENT_KNOWLEDGE + "/paging")
    public ApiResponse<Page<AgentKnowledgeVo>> getPaging(@PathVariable UUID agentId,
                                                          @RequestBody AgentKnowledgeFilter filter) {
        filter.setAgentId(agentId);
        return ApiResponse.ok(knowledgeService.getPaging(filter));
    }

    @GetMapping(EndPoint.Agent.AGENT_KNOWLEDGE + "/{knowledgeId}")
    public ApiResponse<AgentKnowledgeVo> getOne(@PathVariable UUID agentId,
                                                 @PathVariable UUID knowledgeId) {
        return ApiResponse.ok(knowledgeService.getOne(agentId, knowledgeId));
    }

    @DeleteMapping(EndPoint.Agent.AGENT_KNOWLEDGE + "/{knowledgeId}")
    public ApiResponse<Void> delete(@PathVariable UUID agentId, @PathVariable UUID knowledgeId) {
        knowledgeService.delete(agentId, knowledgeId);
        return ApiResponse.ok();
    }

    @PostMapping(value = EndPoint.Agent.AGENT_KNOWLEDGE_IMPORT + "/file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<AgentKnowledgeVo> importFile(@PathVariable UUID agentId,
                                                     @RequestPart("file") MultipartFile file,
                                                     @RequestPart("metadata") Map<String, Object> metadata,
                                                     @RequestPart(value = "name", required = false) String name) {
        return ApiResponse.ok(knowledgeService.importFile(agentId, file, name, metadata));
    }

    @PostMapping(value = EndPoint.Agent.AGENT_KNOWLEDGE_IMPORT + "/files",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<List<AgentKnowledgeVo>> importFiles(@PathVariable UUID agentId,
                                                            @RequestPart("files") List<MultipartFile> files,
                                                            @RequestPart(value = "metadata", required = false) Map<String, Object> metadata) {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("At least one file must be provided.");
        }
        Map<String, Object> meta = metadata != null ? metadata : Map.of();
        List<AgentKnowledgeVo> results = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                results.add(knowledgeService.importFile(agentId, file, file.getOriginalFilename(), meta));
            }
        }
        return ApiResponse.ok(results);
    }

    @PostMapping(EndPoint.Agent.AGENT_KNOWLEDGE_IMPORT + "/url")
    public ApiResponse<AgentKnowledgeVo> importUrl(@PathVariable UUID agentId,
                                                    @RequestBody ImportUrlRequest request) {
        return ApiResponse.ok(knowledgeService.importUrl(agentId, request.getUrl(), request.getName()));
    }

    @PostMapping(EndPoint.Agent.AGENT_KNOWLEDGE_IMPORT + "/inline")
    public ApiResponse<AgentKnowledgeVo> importInline(@PathVariable UUID agentId,
                                                       @RequestBody ImportInlineRequest request) {
        return ApiResponse.ok(knowledgeService.importInline(agentId, request.getContent(), request.getName()));
    }

    @PostMapping(EndPoint.Agent.AGENT_KNOWLEDGE_CHUNKS + "/paging")
    public ApiResponse<Page<KnowledgeChunkVo>> getChunks(@PathVariable UUID agentId,
                                                          @PathVariable UUID knowledgeId,
                                                          @RequestBody AgentKnowledgeFilter filter) {
        return ApiResponse.ok(knowledgeService.getChunks(agentId, knowledgeId, filter));
    }

    @Getter @Setter
    public static class ImportUrlRequest {
        private String url;
        private String name;
    }

    @Getter @Setter
    public static class ImportInlineRequest {
        private String content;
        private String name;
    }
}

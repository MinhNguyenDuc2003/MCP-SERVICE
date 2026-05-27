package com.minh.admin.controller;

import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.admin.dto.request.KnowledgeChunkRequestDto;
import com.minh.admin.dto.response.KnowledgeChunkResponseDto;
import com.minh.admin.service.KnowledgeChunkService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Knowledge Chunks")
@RestController
@RequestMapping(EndPoint.Agent.AGENT_KNOWLEDGE_CHUNKS)
@RequiredArgsConstructor
public class KnowledgeChunkController {

    private final KnowledgeChunkService chunkService;

    @GetMapping
    @Operation(summary = "List all chunks for a knowledge source")
    public ApiResponse<List<KnowledgeChunkVo>> list(@PathVariable UUID agentId,
                                                     @PathVariable UUID knowledgeId) {
        return ApiResponse.ok(chunkService.getByKnowledge(agentId, knowledgeId));
    }

    @GetMapping("/count")
    @Operation(summary = "Count chunks for a knowledge source")
    public ApiResponse<Long> count(@PathVariable UUID agentId,
                                   @PathVariable UUID knowledgeId) {
        return ApiResponse.ok(chunkService.countByKnowledge(agentId, knowledgeId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a single chunk manually")
    public ApiResponse<KnowledgeChunkResponseDto> create(@PathVariable UUID agentId,
                                                          @PathVariable UUID knowledgeId,
                                                          @Valid @RequestBody KnowledgeChunkRequestDto req) {
        int order = chunkService.getNextChunkOrderForKnowledge(agentId, knowledgeId);
        var entity = chunkService.createChunkAndEnqueueEmbedding(
                agentId, knowledgeId, req.getContent(), req.getMetadata(), order);
        return ApiResponse.ok(KnowledgeChunkResponseDto.from(entity));
    }

    @PutMapping("/{chunkId}")
    @Operation(summary = "Update a chunk's content and metadata")
    public ApiResponse<KnowledgeChunkVo> update(@PathVariable UUID agentId,
                                                 @PathVariable UUID knowledgeId,
                                                 @PathVariable UUID chunkId,
                                                 @Valid @RequestBody KnowledgeChunkRequestDto req) {
        return ApiResponse.ok(chunkService.updateChunk(agentId, knowledgeId, chunkId,
                req.getContent(), req.getMetadata()));
    }

    @GetMapping("/search")
    @Operation(summary = "Search similar chunks by text query")
    public ApiResponse<List<KnowledgeChunkResponseDto>> search(@PathVariable UUID agentId,
                                                                @PathVariable UUID knowledgeId,
                                                                @RequestParam String query,
                                                                @RequestParam(defaultValue = "5") int topK) {
        return ApiResponse.ok(chunkService.searchSimilarChunks(agentId, knowledgeId, query, topK));
    }
}

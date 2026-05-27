package com.minh.admin.controller;

import com.minh.admin.data.vo.ChatMessageVo;
import com.minh.admin.service.ChatMessageService;
import com.minh.constants.EndPoint;
import com.minh.enumeration.MessageReaction;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@Tag(name = "Chat")
@RestController
@RequestMapping(EndPoint.Conversation.MESSAGES)
@RequiredArgsConstructor
public class ChatController {

    private final ChatMessageService chatMessageService;

    @GetMapping
    public ApiResponse<List<ChatMessageVo>> listMessages(@PathVariable UUID conversationId) {
        return ApiResponse.ok(chatMessageService.listMessages(conversationId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessage(@PathVariable UUID conversationId,
                                  @RequestParam UUID agentId,
                                  @RequestPart("content") String content,
                                  @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return chatMessageService.sendMessage(conversationId, agentId, content, files);
    }

    @PatchMapping("/{messageId}/reaction")
    public ApiResponse<ChatMessageVo> updateReaction(@PathVariable UUID conversationId,
                                                      @PathVariable UUID messageId,
                                                      @RequestBody ReactionRequest request) {
        return ApiResponse.ok(chatMessageService.updateReaction(conversationId, messageId, request.getReaction()));
    }

    @Getter @Setter
    public static class ReactionRequest {
        private MessageReaction reaction;
    }
}

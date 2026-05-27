package com.minh.admin.controller;

import com.minh.admin.data.vo.ConversationShareVo;
import com.minh.admin.service.ConversationShareService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Tag(name = "Conversation Share")
@RestController
@RequiredArgsConstructor
public class ConversationShareController {

    private final ConversationShareService shareService;

    @PostMapping(EndPoint.Conversation.SHARE)
    public ApiResponse<ConversationShareVo> createShare(@PathVariable UUID conversationId,
                                                         @RequestBody CreateShareRequest request) {
        return ApiResponse.ok(shareService.createShare(conversationId, request.getMessageIds(), request.getExpiresAt()));
    }

    @GetMapping(EndPoint.Conversation.SHARE_VIEW + "/{shareToken}")
    public ApiResponse<ConversationShareVo> getByToken(@PathVariable String shareToken) {
        return ApiResponse.ok(shareService.getByToken(shareToken));
    }

    @Getter @Setter
    public static class CreateShareRequest {
        private List<UUID> messageIds;
        private LocalDateTime expiresAt;
    }
}

package com.minh.admin.controller;

import com.minh.admin.data.vo.ConversationVo;
import com.minh.admin.model.filter.ConversationFilter;
import com.minh.admin.service.ConversationService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Conversation Management")
@RestController
@RequestMapping(EndPoint.Conversation.CONVERSATIONS)
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/paging")
    public ApiResponse<Page<ConversationVo>> getPaging(@RequestBody ConversationFilter filter) {
        return ApiResponse.ok(conversationService.getPaging(filter));
    }

    @GetMapping("/{id}")
    public ApiResponse<ConversationVo> getOne(@PathVariable UUID id) {
        return ApiResponse.ok(conversationService.getOne(id));
    }

    @PostMapping
    public ApiResponse<ConversationVo> create(@RequestBody CreateRequest request) {
        return ApiResponse.ok(conversationService.create(request.getTitle()));
    }

    @PutMapping("/{id}")
    public ApiResponse<ConversationVo> update(@PathVariable UUID id,
                                               @RequestBody CreateRequest request) {
        return ApiResponse.ok(conversationService.update(id, request.getTitle()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        conversationService.delete(id);
        return ApiResponse.ok();
    }

    @Getter @Setter
    public static class CreateRequest {
        private String title;
    }
}

package com.minh.admin.dto;

import com.minh.admin.data.vo.ChatMessageVo;
import com.minh.admin.data.vo.ConversationVo;

public record ChatResponseDto(ConversationVo conversation, ChatMessageVo message) {}

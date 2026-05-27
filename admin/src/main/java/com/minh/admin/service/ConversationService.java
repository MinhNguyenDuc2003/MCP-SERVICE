package com.minh.admin.service;

import com.minh.admin.data.vo.ConversationVo;
import com.minh.admin.model.filter.ConversationFilter;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface ConversationService {

    Page<ConversationVo> getPaging(ConversationFilter filter);

    ConversationVo getOne(UUID id);

    ConversationVo create(String title);

    ConversationVo update(UUID id, String title);

    void delete(UUID id);
}

package com.minh.admin.service;

import com.minh.admin.data.vo.ToolVo;
import com.minh.admin.dto.request.ToolRequestDto;
import com.minh.admin.model.filter.ToolFilter;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface ToolService {

    Page<ToolVo> getPaging(ToolFilter filter);

    List<ToolVo> getActiveTools();

    ToolVo getOne(UUID id);

    ToolVo create(ToolVo toolVo);

    ToolVo update(UUID id, ToolVo toolVo);

    void delete(UUID id);

    void register(ToolRequestDto request);

    List<ToolCallback> loadExternalToolCallbacks();
}

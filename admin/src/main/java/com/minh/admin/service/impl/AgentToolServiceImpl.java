package com.minh.admin.service.impl;

import com.minh.admin.data.entity.AgentToolEntity;
import com.minh.admin.data.mapper.AgentToolMapper;
import com.minh.admin.data.mapper.ToolMapper;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.repository.AgentToolRepository;
import com.minh.admin.data.repository.ToolRepository;
import com.minh.admin.data.vo.AgentToolVo;
import com.minh.admin.dto.response.ToolWithAssignmentResponseDto;
import com.minh.admin.service.AgentToolService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AgentToolServiceImpl extends BaseService implements AgentToolService {

    private final AgentRepository agentRepository;
    private final ToolRepository toolRepository;
    private final AgentToolRepository agentToolRepository;
    private final AgentToolMapper agentToolMapper;
    private final ToolMapper toolMapper;

    @Override
    public List<AgentToolVo> getToolsByAgent(UUID agentId) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        List<AgentToolEntity> assignments = agentToolRepository.findAllByAgentIdAndActiveIsTrue(agentId);
        List<AgentToolVo> vos = agentToolMapper.entitiesToVos(assignments);
        vos.forEach(vo -> toolRepository.findByIdAndDeletedAtIsNull(vo.getToolId())
                .ifPresent(t -> vo.setTool(toolMapper.entityToVo(t))));
        return vos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentToolVo assignTool(UUID agentId, UUID toolId, String config) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        toolRepository.findByIdAndDeletedAtIsNull(toolId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.TOOL_NOT_FOUND));
        if (agentToolRepository.existsByAgentIdAndToolId(agentId, toolId)) {
            throw new BusinessException(CoreMessageCode.TOOL_ALREADY_ASSIGNED);
        }
        AgentToolEntity entity = new AgentToolEntity();
        entity.setAgentId(agentId);
        entity.setToolId(toolId);
        entity.setConfig(config);
        AgentToolVo vo = agentToolMapper.entityToVo(agentToolRepository.save(entity));
        toolRepository.findByIdAndDeletedAtIsNull(toolId)
                .ifPresent(t -> vo.setTool(toolMapper.entityToVo(t)));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTool(UUID agentId, UUID toolId) {
        agentToolRepository.findByAgentIdAndToolId(agentId, toolId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_TOOL_NOT_FOUND));
        agentToolRepository.deleteByAgentIdAndToolId(agentId, toolId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ToolWithAssignmentResponseDto> getToolsWithAssignmentStatus(UUID agentId) {
        agentRepository.findByIdAndDeletedAtIsNull(agentId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));

        Set<UUID> assignedToolIds = agentToolRepository.findAllByAgentIdAndActiveIsTrue(agentId)
                .stream()
                .map(AgentToolEntity::getToolId)
                .collect(Collectors.toSet());

        return toolRepository.findAllByActiveIsTrueAndDeletedAtIsNull()
                .stream()
                .map(t -> ToolWithAssignmentResponseDto.builder()
                        .toolId(t.getId())
                        .toolName(t.getName())
                        .toolDescription(t.getDescription())
                        .assigned(assignedToolIds.contains(t.getId()))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentToolVo updateToolStatus(UUID agentId, UUID toolId, boolean active) {
        AgentToolEntity agentTool = agentToolRepository.findByAgentIdAndToolId(agentId, toolId)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_TOOL_NOT_FOUND));
        agentTool.setActive(active);
        AgentToolVo vo = agentToolMapper.entityToVo(agentToolRepository.save(agentTool));
        toolRepository.findByIdAndDeletedAtIsNull(toolId)
                .ifPresent(t -> vo.setTool(toolMapper.entityToVo(t)));
        return vo;
    }
}

package com.minh.admin.service.impl;

import com.minh.admin.data.entity.AgentEntity;
import com.minh.admin.data.mapper.AgentMapper;
import com.minh.admin.data.repository.AgentRepository;
import com.minh.admin.data.vo.AgentVo;
import com.minh.admin.model.filter.AgentFilter;
import com.minh.admin.service.AgentService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AgentServiceImpl extends BaseService implements AgentService {

    private final AgentRepository agentRepository;
    private final AgentMapper agentMapper;

    @Override
    public Page<AgentVo> getPaging(AgentFilter filter) {
        return agentRepository.getPaging(filter.getPageable(), filter.getSearch())
                .map(agentMapper::entityToVo);
    }

    @Override
    public List<AgentVo> getActiveAgents() {
        return agentMapper.entitiesToVos(agentRepository.findAllByActiveIsTrueAndDeletedAtIsNull());
    }

    @Override
    public AgentVo getOne(UUID id) {
        AgentEntity entity = agentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        return agentMapper.entityToVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentVo create(AgentVo agentVo) {
        if (agentRepository.existsByNameIgnoreCaseAndDeletedAtIsNull(agentVo.getName())) {
            throw new BusinessException(CoreMessageCode.AGENT_NAME_ALREADY_EXIST);
        }
        AgentEntity entity = agentMapper.toEntity(agentVo);
        entity.setId(null);
        applyDefaults(entity);
        AgentEntity saved = agentRepository.save(entity);
        return agentMapper.entityToVo(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AgentVo update(UUID id, AgentVo agentVo) {
        AgentEntity existing = agentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        if (agentRepository.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(agentVo.getName(), id)) {
            throw new BusinessException(CoreMessageCode.AGENT_NAME_ALREADY_EXIST);
        }
        AgentEntity toUpdate = agentMapper.toEntity(agentVo);
        toUpdate.setId(existing.getId());
        toUpdate.setCreatedBy(existing.getCreatedBy());
        toUpdate.setCreatedDate(existing.getCreatedDate());
        applyDefaults(toUpdate);
        AgentEntity saved = agentRepository.save(toUpdate);
        return agentMapper.entityToVo(saved);
    }

    private void applyDefaults(AgentEntity entity) {
        if (entity.getTopP() == null) entity.setTopP(BigDecimal.ONE);
        if (entity.getTemperature() == null) entity.setTemperature(new BigDecimal("1.0"));
        if (entity.getMaxTokens() == null) entity.setMaxTokens(2048);
        if (entity.getFrequencyPenalty() == null) entity.setFrequencyPenalty(BigDecimal.ZERO);
        if (entity.getPresencePenalty() == null) entity.setPresencePenalty(BigDecimal.ZERO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(UUID id) {
        AgentEntity entity = agentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.AGENT_NOT_FOUND));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActive(false);
        agentRepository.save(entity);
    }
}

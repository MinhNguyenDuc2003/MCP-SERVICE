package com.minh.admin.service;

import com.minh.admin.data.vo.AgentVo;
import com.minh.admin.model.filter.AgentFilter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface AgentService {

    Page<AgentVo> getPaging(AgentFilter filter);

    List<AgentVo> getActiveAgents();

    AgentVo getOne(UUID id);

    AgentVo create(AgentVo agentVo);

    AgentVo update(UUID id, AgentVo agentVo);

    void delete(UUID id);
}

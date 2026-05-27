package com.minh.admin.data.repository;

import com.minh.admin.data.entity.AgentToolEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentToolRepository extends JpaRepository<AgentToolEntity, UUID> {

    List<AgentToolEntity> findAllByAgentIdAndActiveIsTrue(UUID agentId);

    Optional<AgentToolEntity> findByAgentIdAndToolId(UUID agentId, UUID toolId);

    boolean existsByAgentIdAndToolId(UUID agentId, UUID toolId);

    void deleteByAgentIdAndToolId(UUID agentId, UUID toolId);

    void deleteAllByAgentId(UUID agentId);
}

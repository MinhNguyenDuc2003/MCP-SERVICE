package com.minh.admin.model.filter;

import com.minh.model.ApiFilter;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AgentKnowledgeFilter extends ApiFilter<Object> {

    private UUID agentId;
}

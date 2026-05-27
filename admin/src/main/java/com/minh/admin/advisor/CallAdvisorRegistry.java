package com.minh.admin.advisor;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CallAdvisorRegistry {

    private final RagAdvisorFactory ragAdvisorFactory;
    private final NoOpCallAdvisor noOpCallAdvisor;

    public List<CallAdvisor> resolveForAgent(UUID agentId) {
        List<CallAdvisor> advisors = new ArrayList<>();

        CallAdvisor ragAdvisor = ragAdvisorFactory.create(agentId);
        if (ragAdvisor != null) {
            advisors.add(ragAdvisor);
        }

        if (advisors.isEmpty()) {
            advisors.add(noOpCallAdvisor);
        }

        return advisors;
    }
}

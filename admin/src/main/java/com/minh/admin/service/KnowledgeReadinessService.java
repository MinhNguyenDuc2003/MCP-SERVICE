package com.minh.admin.service;

import java.util.UUID;

public interface KnowledgeReadinessService {

    void refreshReadiness(UUID knowledgeId);
}

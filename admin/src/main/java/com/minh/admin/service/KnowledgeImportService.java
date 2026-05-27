package com.minh.admin.service;

import java.util.UUID;

public interface KnowledgeImportService {

    int performImport(UUID agentId, UUID knowledgeId);
}

package com.minh.constants;

public final class EndPoint {

    public static class Identity {
        public static final String AUTH = "/auth";
        public static final String USER = "/user";
        public static final String ROLE_PERMISSION = "/role-permission";
    }

    public static class Agent {
        public static final String AGENTS = "/api/agents";
        public static final String AGENT_TOOLS = "/api/agents/{agentId}/tools";
        public static final String AGENT_KNOWLEDGE = "/api/agents/{agentId}/knowledge";
        public static final String AGENT_KNOWLEDGE_IMPORT = "/api/agents/{agentId}/knowledge/import";
        public static final String AGENT_KNOWLEDGE_CHUNKS = "/api/agents/{agentId}/knowledge/{knowledgeId}/chunks";
    }

    public static class Tool {
        public static final String TOOLS = "/api/tools";
    }

    public static class Conversation {
        public static final String CONVERSATIONS = "/api/conversations";
        public static final String MESSAGES = "/api/conversations/{conversationId}/messages";
        public static final String SHARE = "/api/conversations/{conversationId}/share";
        public static final String SHARE_VIEW = "/api/share";
    }

    public static class System {
        public static final String SYSTEM_SETTINGS = "/api/system-settings";
    }

    public static class Usage {
        public static final String USAGE = "/api/usage";
    }

}

package com.minh.constants;

public final class CoreMessageCode {

    public static final String SERVICE_ACCESS_DENIED = "Service access denied";
    public static final String SERVICE_UNAUTHORIZED = "Service unauthorized";

    public static final String USERNAME_IS_ALREADY_EXIST = "username is already exist";
    public static final String CLASS_IN_CHARGE_IS_ALREADY_EXIST = "class in charge is already exist";
    public static final String JWT_GENERATE_FAIL = "jwt generation fail";
    public static final String USERNAME_NOT_FOUND = "username is not found";
    public static final String PASSWORD_IS_INVALID = "password is invalid";
    public static final String USER_ID_NOT_FOUND = "user id is not found";
    public static final String ROLES_IS_NOT_EXIST = "roles id is not exist";
    public static final String ROLES_IS_ALREADY_EXIST = "role is already exist";

    // Agent
    public static final String AGENT_NOT_FOUND = "agent not found";
    public static final String AGENT_NAME_ALREADY_EXIST = "agent name already exist";
    public static final String AGENT_IS_DELETED = "agent is deleted";

    // Tool
    public static final String TOOL_NOT_FOUND = "tool not found";
    public static final String TOOL_NAME_ALREADY_EXIST = "tool name already exist";
    public static final String TOOL_ALREADY_ASSIGNED = "tool already assigned to agent";
    public static final String AGENT_TOOL_NOT_FOUND = "agent tool assignment not found";
    public static final String TOOL_VERIFICATION_FAILED = "MCP tool verification failed, check server URL and credentials";

    // Knowledge
    public static final String KNOWLEDGE_NOT_FOUND = "knowledge not found";
    public static final String KNOWLEDGE_SOURCE_URI_DUPLICATE = "knowledge source uri already exist for this agent";
    public static final String KNOWLEDGE_CHECKSUM_DUPLICATE = "file with same checksum already exist for this agent";
    public static final String KNOWLEDGE_STORAGE_KEY_DUPLICATE = "storage key already exist";
    public static final String KNOWLEDGE_CHUNK_NOT_FOUND = "knowledge chunk not found";
    public static final String KNOWLEDGE_FILE_FIELDS_REQUIRED = "storage_key, original_file_name, checksum_sha256, file_size_bytes are required for FILE source type";
    public static final String KNOWLEDGE_FILE_FIELDS_FORBIDDEN = "file fields must be null for non-FILE source type";

    // Conversation
    public static final String CONVERSATION_NOT_FOUND = "conversation not found";
    public static final String CONVERSATION_ACCESS_DENIED = "conversation access denied";
    public static final String MESSAGE_NOT_FOUND = "message not found";
    public static final String REACTION_ONLY_FOR_ANSWER = "reaction is only allowed on ANSWER messages";

    // Share
    public static final String SHARE_TOKEN_NOT_FOUND = "share token not found";
    public static final String SHARE_TOKEN_EXPIRED = "share token is expired";

    // System Setting
    public static final String SYSTEM_SETTING_NOT_FOUND = "system setting not found";

    // Token Usage
    public static final String TOKEN_QUOTA_EXCEEDED = "daily token quota exceeded";
    public static final String TOKEN_QUOTA_NOT_FOUND = "user token quota not found";
}

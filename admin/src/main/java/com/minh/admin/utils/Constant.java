package com.minh.admin.utils;

public final class Constant {

    public static final String PNG_CONTENT_TYPE = "image/png";

    public static final String SYSTEM_PROMPT =
            "You are a helpful AI assistant. Answer questions clearly, accurately, and concisely. " +
            "If you are unsure about something, say so rather than guessing.";

    public static final String SEARCH_TOOL_INSTRUCTION =
            "When the user asks about specific topics or information that may be in a knowledge base, " +
            "use the available search tools to find relevant context before answering. " +
            "Always base your answers on the retrieved information when available.";

    private Constant() {}
}

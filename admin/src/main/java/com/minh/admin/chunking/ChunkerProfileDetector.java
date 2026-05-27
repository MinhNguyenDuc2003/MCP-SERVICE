package com.minh.admin.chunking;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ChunkerProfileDetector {

    static final int SMALL_TEXT_THRESHOLD = 2_000;
    static final int MEDIUM_TEXT_THRESHOLD = 10_000;
    static final int CSV_SAMPLE_LINES = 5;

    private static final Map<String, String> EXTENSION_TO_PROFILE = Map.ofEntries(
            Map.entry("txt", "markdown"),
            Map.entry("md", "markdown"),
            Map.entry("java", "code"),
            Map.entry("kt", "code"),
            Map.entry("js", "code"),
            Map.entry("ts", "code"),
            Map.entry("py", "code"),
            Map.entry("cpp", "code"),
            Map.entry("c", "code"),
            Map.entry("go", "code"),
            Map.entry("json", "semantic"),
            Map.entry("csv", "semantic"),
            Map.entry("xml", "semantic"),
            Map.entry("pdf", "semantic"),
            Map.entry("docx", "semantic")
    );

    public String detect(String text, String ext) {
        if (ext != null) {
            String profile = EXTENSION_TO_PROFILE.get(ext.toLowerCase());
            if (profile != null) return profile;
        }
        return detectFromText(text);
    }

    public String detectFromText(String text) {
        String trimmed = text.stripLeading();

        if (looksLikeMarkdown(trimmed)) return "markdown";
        if (looksLikeCode(trimmed)) return "code";
        if (looksLikeCsv(trimmed)) return "semantic";
        if (looksLikeJson(trimmed)) return "semantic";
        if (looksLikeXml(trimmed)) return "semantic";
        if (trimmed.length() < SMALL_TEXT_THRESHOLD) return "semantic";
        if (trimmed.length() < MEDIUM_TEXT_THRESHOLD) return "sentence";
        return "semantic";
    }

    private boolean looksLikeJson(String text) {
        return (text.startsWith("{") && text.endsWith("}")) ||
               (text.startsWith("[") && text.endsWith("]"));
    }

    private boolean looksLikeXml(String text) {
        return text.startsWith("<") && text.contains("</");
    }

    private boolean looksLikeCsv(String text) {
        if (!text.contains(",")) return false;
        return text.lines().limit(CSV_SAMPLE_LINES).allMatch(l -> l.contains(","));
    }

    private boolean looksLikeMarkdown(String text) {
        return text.contains("# ") || text.contains("```") ||
               text.contains("* ") || text.contains("- ");
    }

    private boolean looksLikeCode(String text) {
        return text.contains("class ") || text.contains("def ") ||
               text.contains("fun ") || text.contains("public ") ||
               text.contains("private ") ||
               (text.contains("{") && text.contains("}"));
    }
}

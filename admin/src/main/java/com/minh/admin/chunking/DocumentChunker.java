package com.minh.admin.chunking;

import com.minh.admin.configuration.properties.ChunkerProfileConfig;
import com.minh.admin.configuration.properties.ChunkerProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DocumentChunker {

    private final DocumentTextExtractor textExtractor;
    private final ChunkerProfileDetector profileDetector;
    private final Map<String, TokenTextSplitter> splitters;

    public DocumentChunker(ChunkerProperties chunkerProperties,
                            DocumentTextExtractor textExtractor,
                            ChunkerProfileDetector profileDetector) {
        this.textExtractor = textExtractor;
        this.profileDetector = profileDetector;
        this.splitters = buildSplitters(chunkerProperties.getProfiles());
    }

    private Map<String, TokenTextSplitter> buildSplitters(Map<String, ChunkerProfileConfig> profiles) {
        Map<String, TokenTextSplitter> map = new HashMap<>();
        profiles.forEach((name, cfg) -> map.put(name, TokenTextSplitter.builder()
                .withChunkSize(cfg.getChunkSize())
                .withMinChunkSizeChars(cfg.getMinChunkSizeChars())
                .withMinChunkLengthToEmbed(cfg.getMinChunkLengthToEmbed())
                .withMaxNumChunks(cfg.getMaxNumChunks())
                .withKeepSeparator(cfg.isKeepSeparator())
                .build()));
        return map;
    }

    public List<Document> chunkText(String text, Map<String, Object> metadata,
                                     String profileOverride, String extension) {
        String cleaned = normalizeText(text);
        if (cleaned.isBlank()) return Collections.emptyList();

        String profile = profileOverride != null ? profileOverride
                : profileDetector.detect(cleaned, extension);

        TokenTextSplitter splitter = splitters.get(profile);
        if (splitter == null) throw new IllegalArgumentException("Unknown splitter profile: " + profile);

        Map<String, Object> meta = new HashMap<>(metadata);
        meta.put("profile", profile);

        Document root = Document.builder().text(cleaned).metadata(meta).build();
        return splitter.apply(List.of(root)).stream()
                .map(chunk -> Document.builder()
                        .id(chunk.getId())
                        .text(chunk.getText())
                        .metadata(chunk.getMetadata())
                        .build())
                .collect(Collectors.toList());
    }

    public List<Document> chunkText(String text, Map<String, Object> metadata) {
        return chunkText(text, metadata, null, null);
    }

    public List<Document> chunk(InputStream input, String fileName,
                                 Long fileSize, String profileOverride) throws IOException {
        String safeName = fileName != null ? fileName : "unknown";
        String extension = safeName.contains(".")
                ? safeName.substring(safeName.lastIndexOf('.') + 1).toLowerCase()
                : "";

        String extracted = textExtractor.extract(input, extension);
        if (extracted.isBlank()) return Collections.emptyList();

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", safeName);
        metadata.put("extension", extension);
        if (fileSize != null) metadata.put("fileSize", fileSize);

        return chunkText(extracted, metadata, profileOverride, extension);
    }

    private String normalizeText(String text) {
        return text.replace("\r\n", "\n")
                   .replaceAll("\n{2,}", "\n")
                   .strip();
    }
}

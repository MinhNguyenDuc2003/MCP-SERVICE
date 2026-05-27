package com.minh.admin.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "chunker")
@Getter
@Setter
public class ChunkerProperties {
    private Map<String, ChunkerProfileConfig> profiles = defaultProfiles();

    private static Map<String, ChunkerProfileConfig> defaultProfiles() {
        Map<String, ChunkerProfileConfig> map = new HashMap<>();

        ChunkerProfileConfig semantic = new ChunkerProfileConfig();
        semantic.setChunkSize(1000);
        map.put("semantic", semantic);

        ChunkerProfileConfig sentence = new ChunkerProfileConfig();
        sentence.setChunkSize(600);
        map.put("sentence", sentence);

        ChunkerProfileConfig markdown = new ChunkerProfileConfig();
        markdown.setChunkSize(800);
        map.put("markdown", markdown);

        ChunkerProfileConfig code = new ChunkerProfileConfig();
        code.setChunkSize(500);
        code.setKeepSeparator(false);
        map.put("code", code);

        return map;
    }
}

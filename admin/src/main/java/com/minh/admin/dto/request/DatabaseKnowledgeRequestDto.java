package com.minh.admin.dto.request;

import com.minh.enumeration.KnowledgeSourceType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class DatabaseKnowledgeRequestDto implements AgentKnowledgeRequestDto {

    @NotBlank private String dbHost;
    @NotBlank private String dbPort;
    @NotBlank private String dbUser;
    @NotBlank private String dbPassword;
    @NotBlank private String dbQuery;

    @Override
    public KnowledgeSourceType getSourceType() { return KnowledgeSourceType.DATABASE; }

    @Override
    public String getSourceUri() { return null; }

    @Override
    public Map<String, Object> getMetadata() {
        Map<String, Object> m = new HashMap<>();
        m.put("host", dbHost);
        m.put("port", dbPort);
        m.put("user", dbUser);
        m.put("password", dbPassword);
        m.put("query", dbQuery);
        return m;
    }
}

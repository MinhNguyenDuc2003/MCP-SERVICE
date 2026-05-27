package com.minh.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AgentKnowledgeImportResponseDto {
    private final List<AgentKnowledgeResponseDto> knowledge;
    private final List<String> fileNames;

    public static AgentKnowledgeImportResponseDto empty() {
        return new AgentKnowledgeImportResponseDto(List.of(), List.of());
    }
}

package com.minh.admin.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class FileKnowledgeImportConfigRequestDto {
    private Map<String, Object> metadata = new HashMap<>();
}

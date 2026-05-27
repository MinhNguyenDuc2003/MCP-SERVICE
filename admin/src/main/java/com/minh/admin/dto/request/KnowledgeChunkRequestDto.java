package com.minh.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class KnowledgeChunkRequestDto {

    @NotBlank
    private String content;
    private Map<String, Object> metadata = new HashMap<>();
}

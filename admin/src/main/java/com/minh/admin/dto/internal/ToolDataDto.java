package com.minh.admin.dto.internal;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ToolDataDto {

    @NotBlank
    private String name;
    private String type;
    private String baseUrl;
    private String description;
    private Map<String, Object> definition;
    private Map<String, Object> config;
    private boolean active = true;

    public ToolDataDto(String name, String type, String baseUrl,
                       String description, Map<String, Object> definition) {
        this.name = name;
        this.type = type;
        this.baseUrl = baseUrl;
        this.description = description;
        this.definition = definition;
        this.active = true;
    }
}

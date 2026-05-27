package com.minh.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ToolRequestDto {

    @NotBlank private String baseUrl;
    @NotBlank private String transportType;
    @NotBlank private String endpoint;
    private AuthenticationRequestDto authorization;
}

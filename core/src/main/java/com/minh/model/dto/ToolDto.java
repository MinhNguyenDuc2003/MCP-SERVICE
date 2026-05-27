package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class ToolDto extends BaseDto {

    private UUID id;
    private String name;
    private String type;
    private String description;
    private String definition;
    private String baseUrl;
    private String connectionConfig;
    private LocalDateTime deletedAt;
}

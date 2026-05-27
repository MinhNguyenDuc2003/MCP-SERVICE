package com.minh.admin.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class ChatMessageMediaVo {

    private UUID id;
    private UUID chatMessageId;
    private String fileName;
    private Long fileSize;
    private String contentType;
}

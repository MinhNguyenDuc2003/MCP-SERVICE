package com.minh.admin.dto;

import com.minh.admin.validation.ValidChatFile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@ValidChatFile
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequestDto {

    @NotBlank(message = "Question must not be blank")
    private String question;

    private UUID conversationId;

    @Size(max = 3, message = "Maximum 3 files allowed")
    private List<MultipartFile> files;

    private UUID agentId;

    private String correlationId = "";
}

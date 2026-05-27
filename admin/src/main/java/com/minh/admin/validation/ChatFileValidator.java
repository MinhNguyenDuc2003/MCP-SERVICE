package com.minh.admin.validation;

import com.minh.admin.dto.ChatRequestDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

public class ChatFileValidator implements ConstraintValidator<ValidChatFile, ChatRequestDto> {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L; // 10 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "txt", "md", "docx", "csv", "json");

    @Override
    public boolean isValid(ChatRequestDto dto, ConstraintValidatorContext ctx) {
        List<MultipartFile> files = dto.getFiles();
        if (files == null || files.isEmpty()) return true;

        for (MultipartFile file : files) {
            if (file.getSize() > MAX_FILE_SIZE) {
                ctx.disableDefaultConstraintViolation();
                ctx.buildConstraintViolationWithTemplate(
                        "File '" + file.getOriginalFilename() + "' exceeds 10MB limit")
                        .addConstraintViolation();
                return false;
            }
            String name = file.getOriginalFilename();
            if (name != null) {
                int dot = name.lastIndexOf('.');
                String ext = dot >= 0 ? name.substring(dot + 1).toLowerCase() : "";
                if (!ALLOWED_EXTENSIONS.contains(ext)) {
                    ctx.disableDefaultConstraintViolation();
                    ctx.buildConstraintViolationWithTemplate(
                            "File type '." + ext + "' is not allowed")
                            .addConstraintViolation();
                    return false;
                }
            }
        }
        return true;
    }
}

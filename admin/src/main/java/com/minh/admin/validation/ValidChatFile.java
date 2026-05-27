package com.minh.admin.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ChatFileValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidChatFile {
    String message() default "Invalid file: must be a supported type (pdf, txt, md, docx) and under 10MB";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

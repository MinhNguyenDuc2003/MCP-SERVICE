package com.minh.admin.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class SystemSettingResponseDto {
    private final UUID id;
    private final String siteName;
    private final Integer maximumUser;
    private final Integer sessionTimeout;
    private final Integer maximumSizeFileUpload;
    private final String allowedFileTypes;
    private final Boolean maintenanceMode;
    private final Boolean userRegistration;
    private final Boolean emailVerification;
}

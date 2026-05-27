package com.minh.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SystemSettingRequestDto {

    @NotBlank  private String siteName;
    @NotNull   private Integer maximumUser;
    @NotNull   private Integer sessionTimeout;
    @NotNull   private Integer maximumSizeFileUpload;
    @NotBlank  private String allowedFileTypes;
    @NotNull   private Boolean maintenanceMode;
    @NotNull   private Boolean userRegistration;
    @NotNull   private Boolean emailVerification;
}

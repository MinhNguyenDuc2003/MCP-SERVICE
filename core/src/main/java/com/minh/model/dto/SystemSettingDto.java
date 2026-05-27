package com.minh.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class SystemSettingDto extends BaseDto {

    private UUID id;
    private String siteName;
    private Integer maximumUser;
    private Integer sessionTimeout;
    private Integer maximumSizeFileUpload;
    private String allowedFileTypes;
    private Boolean maintenanceMode;
    private Boolean userRegistration;
    private Boolean emailVerification;
}

package com.minh.admin.data.entity;

import com.minh.admin.data.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "mcp_project", name = "system_setting")
public class SystemSettingEntity extends BaseEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "site_name", nullable = false, length = 255)
    private String siteName;

    @Column(name = "maximum_user", nullable = false)
    private Integer maximumUser;

    @Column(name = "session_timeout", nullable = false)
    private Integer sessionTimeout;

    @Column(name = "maximum_size_file_upload", nullable = false)
    private Integer maximumSizeFileUpload;

    @Column(name = "allowed_file_types", length = 255)
    private String allowedFileTypes;

    @Column(name = "maintenance_mode", nullable = false)
    private Boolean maintenanceMode;

    @Column(name = "user_registration", nullable = false)
    private Boolean userRegistration;

    @Column(name = "email_verification", nullable = false)
    private Boolean emailVerification;
}

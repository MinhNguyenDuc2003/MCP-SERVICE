package com.minh.admin.data.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.RoleDto;
import com.minh.model.dto.authentication.UserInfoDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class UserInfoVo extends UserInfoDto {

    private String accessToken;
    private Boolean valid;
    private String roleStrs;

    private List<RoleDto> roles = new ArrayList<>();
    private List<PermissionDto> permissions = new ArrayList<>();

}

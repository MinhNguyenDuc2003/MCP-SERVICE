package com.minh.admin.data.vo.projection;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface UserInfoProjection {

    Long getId();

    String getUsername();

    String getPassword();

    String getFullName();

    String getEmail();

    String getCic();

    Boolean getStatus();

    String getRoleStrs();

}

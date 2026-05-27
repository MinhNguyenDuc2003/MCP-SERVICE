package com.minh.admin.dto.request;

import com.minh.admin.model.AuthType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthenticationRequestDto {
    private AuthType type = AuthType.NONE;
    private String token;
    private String headerName;
}

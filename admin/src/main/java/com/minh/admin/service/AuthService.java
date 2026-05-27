package com.minh.admin.service;

import com.minh.admin.data.vo.UserInfoVo;
import com.minh.model.dto.authentication.UserInfoDto;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface AuthService {

    UserInfoVo authenticate(UserInfoDto userDto) throws ParseException, JOSEException;

    UserInfoVo introspect(UserInfoVo userInfoVo);

    UserInfoVo refreshToken(UserInfoVo userInfoVo) throws ParseException, JOSEException;

}

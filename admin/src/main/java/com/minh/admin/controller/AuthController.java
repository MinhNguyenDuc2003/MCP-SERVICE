package com.minh.admin.controller;

import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.service.AuthService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import com.minh.model.dto.authentication.UserInfoDto;
import com.nimbusds.jose.JOSEException;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@Slf4j
@Tag(name = EndPoint.Identity.AUTH)
@RestController(EndPoint.Identity.AUTH)
@RequestMapping(EndPoint.Identity.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<UserInfoVo> login(@RequestBody UserInfoDto userDto) throws ParseException, JOSEException {
        return ApiResponse.ok(authService.authenticate(userDto));
    }

    @PostMapping("/introspect")
    public ApiResponse<UserInfoVo> authenticate(@RequestBody UserInfoVo userInfoVo) {
        return ApiResponse.ok(authService.introspect(userInfoVo));
    }

    @PostMapping("/refresh")
    public ApiResponse<UserInfoVo> refresh(@RequestBody UserInfoVo userInfoVo) throws ParseException, JOSEException {
        return ApiResponse.ok(authService.refreshToken(userInfoVo));
    }

}

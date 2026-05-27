package com.minh.admin.controller;

import com.minh.admin.data.vo.SystemSettingVo;
import com.minh.admin.service.SystemSettingService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "System Settings")
@RestController
@RequestMapping(EndPoint.System.SYSTEM_SETTINGS)
@RequiredArgsConstructor
public class SystemSettingController {

    private final SystemSettingService systemSettingService;

    @GetMapping
    public ApiResponse<SystemSettingVo> get() {
        return ApiResponse.ok(systemSettingService.get());
    }

    @PutMapping
    public ApiResponse<SystemSettingVo> update(@RequestBody SystemSettingVo settingVo) {
        return ApiResponse.ok(systemSettingService.update(settingVo));
    }
}

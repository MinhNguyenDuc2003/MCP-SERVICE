package com.minh.admin.service;

import com.minh.admin.data.vo.SystemSettingVo;

public interface SystemSettingService {

    SystemSettingVo get();

    SystemSettingVo update(SystemSettingVo settingVo);
}

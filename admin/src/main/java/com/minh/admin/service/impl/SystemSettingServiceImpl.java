package com.minh.admin.service.impl;

import com.minh.admin.data.entity.SystemSettingEntity;
import com.minh.admin.data.mapper.SystemSettingMapper;
import com.minh.admin.data.repository.SystemSettingRepository;
import com.minh.admin.data.vo.SystemSettingVo;
import com.minh.admin.service.SystemSettingService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.service.base.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class SystemSettingServiceImpl extends BaseService implements SystemSettingService {

    private static final UUID SINGLETON_ID = UUID.fromString("67078936-185a-43f7-b36c-03b3e7aff4f0");

    private final SystemSettingRepository settingRepository;
    private final SystemSettingMapper settingMapper;

    @Override
    public SystemSettingVo get() {
        SystemSettingEntity entity = settingRepository.findById(SINGLETON_ID)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.SYSTEM_SETTING_NOT_FOUND));
        return settingMapper.entityToVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SystemSettingVo update(SystemSettingVo settingVo) {
        SystemSettingEntity existing = settingRepository.findById(SINGLETON_ID)
                .orElseThrow(() -> new BusinessException(CoreMessageCode.SYSTEM_SETTING_NOT_FOUND));
        SystemSettingEntity toUpdate = settingMapper.toEntity(settingVo);
        toUpdate.setId(SINGLETON_ID);
        toUpdate.setCreatedBy(existing.getCreatedBy());
        toUpdate.setCreatedDate(existing.getCreatedDate());
        return settingMapper.entityToVo(settingRepository.save(toUpdate));
    }
}

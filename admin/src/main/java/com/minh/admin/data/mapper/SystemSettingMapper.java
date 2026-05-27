package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.SystemSettingEntity;
import com.minh.admin.data.vo.SystemSettingVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.SystemSettingDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface SystemSettingMapper extends BaseMapper<SystemSettingEntity, SystemSettingDto> {

    @Named("entityToVo")
    SystemSettingVo entityToVo(SystemSettingEntity entity);
}

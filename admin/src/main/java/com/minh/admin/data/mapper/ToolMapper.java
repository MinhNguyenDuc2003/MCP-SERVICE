package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.ToolEntity;
import com.minh.admin.data.vo.ToolVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.ToolDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface ToolMapper extends BaseMapper<ToolEntity, ToolDto> {

    @Named("entityToVo")
    ToolVo entityToVo(ToolEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<ToolVo> entitiesToVos(List<ToolEntity> entities);
}

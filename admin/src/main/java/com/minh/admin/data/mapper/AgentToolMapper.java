package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.AgentToolEntity;
import com.minh.admin.data.vo.AgentToolVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.AgentToolDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface AgentToolMapper extends BaseMapper<AgentToolEntity, AgentToolDto> {

    @Named("entityToVo")
    AgentToolVo entityToVo(AgentToolEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<AgentToolVo> entitiesToVos(List<AgentToolEntity> entities);
}

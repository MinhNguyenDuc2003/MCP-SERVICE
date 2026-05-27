package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.AgentEntity;
import com.minh.admin.data.vo.AgentVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.AgentDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface AgentMapper extends BaseMapper<AgentEntity, AgentDto> {

    @Named("entityToVo")
    @Mapping(target = "deleted", expression = "java(entity.getDeletedAt() != null)")
    AgentVo entityToVo(AgentEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<AgentVo> entitiesToVos(List<AgentEntity> entities);
}

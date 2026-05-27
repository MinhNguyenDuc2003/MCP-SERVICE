package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.AgentKnowledgeEntity;
import com.minh.admin.data.vo.AgentKnowledgeVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.AgentKnowledgeDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface AgentKnowledgeMapper extends BaseMapper<AgentKnowledgeEntity, AgentKnowledgeDto> {

    @Named("entityToVo")
    AgentKnowledgeVo entityToVo(AgentKnowledgeEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<AgentKnowledgeVo> entitiesToVos(List<AgentKnowledgeEntity> entities);
}

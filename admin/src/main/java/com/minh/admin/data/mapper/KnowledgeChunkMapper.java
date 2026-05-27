package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.KnowledgeChunkEntity;
import com.minh.admin.data.vo.KnowledgeChunkVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.KnowledgeChunkDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface KnowledgeChunkMapper extends BaseMapper<KnowledgeChunkEntity, KnowledgeChunkDto> {

    @Named("entityToVo")
    KnowledgeChunkVo entityToVo(KnowledgeChunkEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<KnowledgeChunkVo> entitiesToVos(List<KnowledgeChunkEntity> entities);
}

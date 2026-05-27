package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.ConversationEntity;
import com.minh.admin.data.vo.ConversationVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.ConversationDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface ConversationMapper extends BaseMapper<ConversationEntity, ConversationDto> {

    @Named("entityToVo")
    ConversationVo entityToVo(ConversationEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<ConversationVo> entitiesToVos(List<ConversationEntity> entities);
}

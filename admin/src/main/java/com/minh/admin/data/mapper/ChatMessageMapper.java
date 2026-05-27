package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.ChatMessageEntity;
import com.minh.admin.data.vo.ChatMessageVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.ChatMessageDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface ChatMessageMapper extends BaseMapper<ChatMessageEntity, ChatMessageDto> {

    @Named("entityToVo")
    ChatMessageVo entityToVo(ChatMessageEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<ChatMessageVo> entitiesToVos(List<ChatMessageEntity> entities);
}

package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.TokenUsageLogEntity;
import com.minh.admin.data.vo.TokenUsageLogVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.TokenUsageLogDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        componentModel = "spring")
public interface TokenUsageMapper extends BaseMapper<TokenUsageLogEntity, TokenUsageLogDto> {

    @Named("entityToVo")
    TokenUsageLogVo entityToVo(TokenUsageLogEntity entity);

    @Named("entitiesToVos")
    @IterableMapping(qualifiedByName = "entityToVo")
    List<TokenUsageLogVo> entitiesToVos(List<TokenUsageLogEntity> entities);
}

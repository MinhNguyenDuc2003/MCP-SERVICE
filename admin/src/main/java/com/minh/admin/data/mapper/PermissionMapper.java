package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.PermissionEntity;
import com.minh.admin.data.vo.projection.PermissionProjection;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.authentication.PermissionDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        componentModel = "spring",
        uses = {

        })
public interface PermissionMapper extends BaseMapper<PermissionEntity, PermissionDto> {

    @Named("proToDto")
    PermissionDto proToDto(PermissionProjection projection);

    @Named("prosToDtos")
    @IterableMapping(qualifiedByName = "proToDto")
    List<PermissionDto> prosToDtos(List<PermissionProjection> projection);

}

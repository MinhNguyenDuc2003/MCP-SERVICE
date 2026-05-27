package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.RoleEntity;
import com.minh.admin.data.entity.UserInfoEntity;
import com.minh.admin.data.vo.RoleVo;
import com.minh.admin.data.vo.UserInfoVo;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.authentication.RoleDto;
import com.minh.model.dto.authentication.UserInfoDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        componentModel = "spring",
        uses = {

        })
public interface RoleMapper extends BaseMapper<RoleEntity, RoleDto> {

    @Named("entityToVo")
    RoleVo entityToVo(RoleEntity roleEntity);

}

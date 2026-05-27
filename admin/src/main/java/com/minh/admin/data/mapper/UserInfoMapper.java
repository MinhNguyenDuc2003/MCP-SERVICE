package com.minh.admin.data.mapper;

import com.minh.admin.data.entity.UserInfoEntity;
import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.data.vo.projection.UserInfoProjection;
import com.minh.mapper.BaseMapper;
import com.minh.model.dto.authentication.UserInfoDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        componentModel = "spring",
        uses = {

        })
public interface UserInfoMapper extends BaseMapper<UserInfoEntity, UserInfoDto> {

    @Named("entityToVo")
    UserInfoVo entityToVo(UserInfoEntity entity);

    @Named("proToVo")
    UserInfoVo proToVo(UserInfoProjection projection);

    @Named("prosToVos")
    @IterableMapping(qualifiedByName = "proToVo")
    List<UserInfoVo> prosToVos(List<UserInfoProjection> projection);

}

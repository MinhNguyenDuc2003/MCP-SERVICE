package com.minh.admin.service.impl;

import com.minh.admin.data.entity.RoleEntity;
import com.minh.admin.data.entity.UserInfoEntity;
import com.minh.admin.data.entity.UserRoleEntity;
import com.minh.admin.data.mapper.PermissionMapper;
import com.minh.admin.data.mapper.RoleMapper;
import com.minh.admin.data.mapper.UserInfoMapper;
import com.minh.admin.data.repository.PermissionRepository;
import com.minh.admin.data.repository.RoleRepository;
import com.minh.admin.data.repository.UserInfoRepository;
import com.minh.admin.data.repository.UserRoleRepository;
import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.model.filter.UserInfoFilter;
import com.minh.admin.service.UserService;
import com.minh.constants.CoreMessageCode;
import com.minh.enumeration.ActiveEnum;
import com.minh.exception.BusinessException;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.RoleDto;
import com.minh.utils.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PermissionMapper permissionMapper;
    private final PermissionRepository permissionRepository;

    private final UserInfoRepository userInfoRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    private final UserInfoMapper userInfoMapper;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVo create(UserInfoVo userInfoVo) {
        if (userInfoRepository.findByUsernameAndActive(userInfoVo.getUsername(), ActiveEnum.ACTIVE.status()).isPresent()) {
            throw new BusinessException(CoreMessageCode.USERNAME_IS_ALREADY_EXIST);
        }

        if (userInfoRepository.findByCicAndActive(userInfoVo.getCic(), ActiveEnum.ACTIVE.status()).isPresent()) {
            throw new BusinessException(CoreMessageCode.CLASS_IN_CHARGE_IS_ALREADY_EXIST);
        }

        userInfoVo.setPassword(HashUtil.hash(userInfoVo.getPassword()));
        UserInfoEntity savedUser = userInfoRepository.saveAndFlush(userInfoMapper.toEntity(userInfoVo));

        userInfoVo.getRoles().forEach(o -> {
            UserRoleEntity userRoleEntity = new UserRoleEntity();
            userRoleEntity.setRoleId(o.getId());
            userRoleEntity.setUserId(savedUser.getId());
            userRoleRepository.save(userRoleEntity);
        });

        return userInfoVo;
    }

    @Override
    public UserInfoVo getOne(Long id) {
        Optional<UserInfoEntity> existUser = userInfoRepository.findByIdAndActive(id, ActiveEnum.ACTIVE.status());
        if (existUser.isEmpty()) {
            throw new BusinessException(CoreMessageCode.USER_ID_NOT_FOUND);
        }
        UserInfoVo userInfoVo = userInfoMapper.entityToVo(existUser.get());
        userInfoVo.setPassword(null);

        List<UserRoleEntity> userRole = userRoleRepository.findAllByUserId(id);
        List<RoleDto> roleDtos = roleMapper.toDto(roleRepository.findAllByIdIn(userRole.stream().map(UserRoleEntity::getRoleId).collect(Collectors.toList())));
        userInfoVo.setRoles(roleDtos);

        List<PermissionDto> permissionDtos = permissionMapper.prosToDtos(permissionRepository.getAllPermissionByUserId(id));
        userInfoVo.setPermissions(permissionDtos);

        return userInfoVo;
    }

    @Override
    public Page<UserInfoVo> getPaging(UserInfoFilter userFilter) {
        return userInfoRepository.getPaging(userFilter.getPageable(), userFilter.getSearch())
                .map(userInfoMapper::proToVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVo update(UserInfoVo userInfoVo) {
        Optional<UserInfoEntity> userInfo = userInfoRepository.findByIdAndActive(userInfoVo.getId(), ActiveEnum.ACTIVE.status());
        if (userInfo.isEmpty()) {
            throw new BusinessException(CoreMessageCode.USER_ID_NOT_FOUND);
        }

        if (ObjectUtils.isEmpty(userInfoVo.getPassword())) {
            userInfoVo.setPassword(userInfo.get().getPassword());
        } else {
            userInfoVo.setPassword(HashUtil.hash(userInfoVo.getPassword()));
        }
        userInfoRepository.save(userInfoMapper.toEntity(userInfoVo));

        List<Long> roleIds = userInfoVo.getRoles()
                .stream()
                .map(RoleDto::getId)
                .collect(Collectors.toList());

        if (ObjectUtils.isNotEmpty(roleIds)) {
            List<Long> rolesInDb = roleRepository.findAllByIdIn(roleIds)
                    .stream()
                    .map(RoleEntity::getId)
                    .toList();
            List<Long> rolesMissing = roleIds
                    .stream()
                    .filter(roleId -> !rolesInDb.contains(roleId))
                    .collect(Collectors.toList());
            if (ObjectUtils.isNotEmpty(rolesMissing)) {
                throw new BusinessException(CoreMessageCode.ROLES_IS_NOT_EXIST);
            }
            List<UserRoleEntity> userRoles = new ArrayList<>();
            roleIds.forEach(roleId -> {
                UserRoleEntity userRoleEntity = new UserRoleEntity();
                userRoleEntity.setRoleId(roleId);
                userRoleEntity.setUserId(userInfoVo.getId());
                userRoles.add(userRoleEntity);
            });
            userRoleRepository.deleteAllByUserId(userInfoVo.getId());
            userRoleRepository.saveAll(userRoles);
        } else {
            throw new BusinessException(CoreMessageCode.ROLES_IS_NOT_EXIST);
        }
        userInfoVo.setPassword(null);
        return userInfoVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVo deleteById(Long id) {
        Optional<UserInfoEntity> userInfo = userInfoRepository.findByIdAndActive(id, ActiveEnum.ACTIVE.status());
        if (userInfo.isEmpty()) {
            throw new BusinessException(CoreMessageCode.USER_ID_NOT_FOUND);
        }
        UserInfoEntity userInfoEntity = userInfo.get();
        userInfoEntity.setActive(false);
        userInfoRepository.save(userInfoEntity);
        return userInfoMapper.entityToVo(userInfo.get());
    }
}

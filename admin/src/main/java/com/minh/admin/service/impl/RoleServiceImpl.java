package com.minh.admin.service.impl;

import com.minh.admin.data.entity.RoleEntity;
import com.minh.admin.data.entity.RolePermissionEntity;
import com.minh.admin.data.mapper.PermissionMapper;
import com.minh.admin.data.mapper.RoleMapper;
import com.minh.admin.data.repository.PermissionRepository;
import com.minh.admin.data.repository.RolePermissionRepository;
import com.minh.admin.data.repository.RoleRepository;
import com.minh.admin.data.vo.RoleVo;
import com.minh.admin.service.RoleService;
import com.minh.constants.CoreMessageCode;
import com.minh.exception.BusinessException;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.RoleDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public List<RoleDto> getAll() {
        return roleMapper.toDto(roleRepository.findAll());
    }

    @Override
    public List<PermissionDto> getPermissionByRoleId(Long roleId) {
        List<Long> permissionIds = rolePermissionRepository.findAllByRoleId(roleId).stream()
                .map(RolePermissionEntity::getPermissionId)
                .collect(Collectors.toList());
        if (ObjectUtils.isEmpty(permissionIds)) {
            return Collections.emptyList();
        }
        return permissionMapper.toDto(permissionRepository.findAllByIdIn(permissionIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleDto create(RoleVo roleVo) {
        if (roleRepository.findByCode(roleVo.getCode()).isPresent()) {
            throw new BusinessException(CoreMessageCode.ROLES_IS_ALREADY_EXIST);
        }
        RoleEntity roleEntity = roleRepository.saveAndFlush(roleMapper.toEntity(roleVo));
        List<RolePermissionEntity> rolePermissionEntities = new ArrayList<>();
        roleVo.getPermissionIds().forEach(permissionId -> {
            RolePermissionEntity entity = new RolePermissionEntity();
            entity.setRoleId(roleEntity.getId());
            entity.setPermissionId(permissionId);
            rolePermissionEntities.add(entity);
        });
        rolePermissionRepository.saveAll(rolePermissionEntities);
        return roleMapper.toDto(roleEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleDto update(RoleVo roleVo) {
        if (ObjectUtils.isEmpty(roleVo.getId()) || roleRepository.findById(roleVo.getId()).isEmpty()) {
            throw new BusinessException(CoreMessageCode.ROLES_IS_NOT_EXIST);
        }
        RoleEntity roleEntity = roleRepository.save(roleMapper.toEntity(roleVo));
        rolePermissionRepository.deleteByRoleId(roleVo.getId());
        roleVo.getPermissionIds().forEach(permissionId -> {
            RolePermissionEntity entity = new RolePermissionEntity();
            entity.setRoleId(roleVo.getId());
            entity.setPermissionId(permissionId);
            rolePermissionRepository.save(entity);
        });
        return roleMapper.toDto(roleEntity);
    }

    @Override
    public RoleVo getRoleById(Long roleId) {
        Optional<RoleEntity> roleEntity = roleRepository.findById(roleId);
        if (roleEntity.isEmpty()) {
            throw new BusinessException(CoreMessageCode.ROLES_IS_NOT_EXIST);
        }
        RoleVo roleVo = roleMapper.entityToVo(roleEntity.get());
        List<Long> permissionIds = rolePermissionRepository.findAllByRoleId(roleId).stream()
                .map(RolePermissionEntity::getPermissionId)
                .collect(Collectors.toList());
        roleVo.setPermissions(permissionMapper.toDto(permissionRepository.findAllByIdIn(permissionIds)));
        return roleVo;
    }

}

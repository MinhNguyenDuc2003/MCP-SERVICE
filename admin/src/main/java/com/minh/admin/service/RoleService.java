package com.minh.admin.service;

import com.minh.admin.data.vo.RoleVo;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.RoleDto;

import java.util.List;

public interface RoleService {

    List<RoleDto> getAll();

    List<PermissionDto> getPermissionByRoleId(Long roleId);

    RoleDto create(RoleVo roleVo);

    RoleDto update(RoleVo roleVo);

    RoleVo getRoleById(Long roleId);
}

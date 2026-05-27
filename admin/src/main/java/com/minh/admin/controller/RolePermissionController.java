package com.minh.admin.controller;

import com.minh.admin.data.vo.RoleVo;
import com.minh.admin.service.RoleService;
import com.minh.constants.EndPoint;
import com.minh.model.ApiResponse;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.RoleDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = EndPoint.Identity.ROLE_PERMISSION)
@RestController(EndPoint.Identity.ROLE_PERMISSION)
@RequestMapping(EndPoint.Identity.ROLE_PERMISSION)
@RequiredArgsConstructor
public class RolePermissionController {

    private final RoleService roleService;

    @GetMapping("roles")
    public ApiResponse<List<RoleDto>> getAllRoles() {
        return ApiResponse.ok(roleService.getAll());
    }

    @GetMapping("/{roleId}")
    public ApiResponse<List<PermissionDto>> getPermissionByRoleId(@PathVariable("roleId") Long roleId) {
        return ApiResponse.ok(roleService.getPermissionByRoleId(roleId));
    }

    @GetMapping("/roles/{roleId}")
    public ApiResponse<RoleVo> getRoleById(@PathVariable("roleId") Long roleId) {
        return ApiResponse.ok(roleService.getRoleById(roleId));
    }

    @PostMapping("roles")
    public ApiResponse<RoleDto> createRole(@RequestBody RoleVo roleVo) {
        return ApiResponse.ok(roleService.create(roleVo));
    }

    @PutMapping("roles")
    public ApiResponse<RoleDto> updateRole(@RequestBody RoleVo roleVo) {
        return ApiResponse.ok(roleService.update(roleVo));
    }

}

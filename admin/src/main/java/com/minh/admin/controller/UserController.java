package com.minh.admin.controller;

import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.model.filter.UserInfoFilter;
import com.minh.admin.service.UserService;
import com.minh.constants.EndPoint;
import com.minh.enumeration.PermissionEnum;
import com.minh.model.ApiResponse;
import com.minh.service.aspect.Authorized;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@Tag(name = EndPoint.Identity.USER)
@RestController(EndPoint.Identity.USER)
@RequestMapping(EndPoint.Identity.USER)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/paging")
    @Authorized(hasAll = {PermissionEnum.ADMIN})
    public ApiResponse<Page<UserInfoVo>> getPaging(@RequestBody UserInfoFilter userFilter) {
        return ApiResponse.ok(userService.getPaging(userFilter));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserInfoVo> getOne(@PathVariable Long id) {
        return ApiResponse.ok(userService.getOne(id));
    }

    @PostMapping
    public ApiResponse<UserInfoVo> createUser(@RequestBody UserInfoVo userInfoVo) {
        return ApiResponse.ok(userService.create(userInfoVo));
    }

    @PutMapping
    public ApiResponse<UserInfoVo> updateUser(@RequestBody UserInfoVo userInfoVo) {
        return ApiResponse.ok(userService.update(userInfoVo));
    }

    @DeleteMapping
    public ApiResponse<UserInfoVo> delete(@RequestParam Long id) {
        return ApiResponse.ok(userService.deleteById(id));
    }

}

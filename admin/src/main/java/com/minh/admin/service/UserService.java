package com.minh.admin.service;

import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.model.filter.UserInfoFilter;
import org.springframework.data.domain.Page;

public interface UserService {

    UserInfoVo create(UserInfoVo userInfoVo);

    UserInfoVo getOne(Long id);

    Page<UserInfoVo> getPaging(UserInfoFilter userFilter);

    UserInfoVo update(UserInfoVo userInfoVo);

    UserInfoVo deleteById(Long id);

}

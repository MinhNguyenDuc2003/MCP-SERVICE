package com.minh.admin.service.impl;

import com.minh.admin.data.entity.UserInfoEntity;
import com.minh.admin.data.mapper.PermissionMapper;
import com.minh.admin.data.mapper.UserInfoMapper;
import com.minh.admin.data.repository.PermissionRepository;
import com.minh.admin.data.repository.UserInfoRepository;
import com.minh.admin.data.vo.UserInfoVo;
import com.minh.admin.service.AuthService;
import com.minh.constants.CoreMessageCode;
import com.minh.enumeration.ActiveEnum;
import com.minh.exception.AuthenticationException;
import com.minh.exception.BusinessException;
import com.minh.model.dto.authentication.PermissionDto;
import com.minh.model.dto.authentication.UserInfoDto;
import com.minh.service.security.JwtService;
import com.minh.utils.HashUtil;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;

    private final UserInfoRepository userInfoRepository;
    private final PermissionRepository permissionRepository;

    private final UserInfoMapper userInfoMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public UserInfoVo authenticate(UserInfoDto userDto) throws ParseException, JOSEException {
        Optional<UserInfoEntity> user = userInfoRepository.findByUsernameAndActive(userDto.getUsername(), ActiveEnum.ACTIVE.status());
        if (user.isEmpty()) {
            throw new BusinessException(CoreMessageCode.USERNAME_NOT_FOUND);
        }
        if (!user.get().getPassword().equals(HashUtil.hash(userDto.getPassword()))) {
            throw new BusinessException(CoreMessageCode.PASSWORD_IS_INVALID);
        }
        UserInfoVo userInfoVo = userInfoMapper.entityToVo(user.get());
        userInfoVo.setPassword(null);
        List<PermissionDto> permissionDtos = permissionMapper.prosToDtos(permissionRepository.getAllPermissionByUserId(user.get().getId()));
        userInfoVo.setPermissions(permissionDtos);
        userInfoVo.setAccessToken(jwtService.generateToken(user.get().getId(), user.get().getUsername(), permissionDtos));
        return userInfoVo;
    }

    @Override
    public UserInfoVo introspect(UserInfoVo userInfoVo) {
        String token = userInfoVo.getAccessToken();
        boolean isValid = true;

        try {
            jwtService.verifyToken(token, false);
        } catch (AuthenticationException | JOSEException | ParseException e) {
            isValid = false;
        }
        userInfoVo.setValid(isValid);
        return userInfoVo;
    }

    @Override
    public UserInfoVo refreshToken(UserInfoVo userInfoVo) throws ParseException, JOSEException {
        String token = userInfoVo.getAccessToken();
        Optional<UserInfoEntity> user = userInfoRepository.findByIdAndActive(jwtService.extractUserId(token), ActiveEnum.ACTIVE.status());
        if (user.isEmpty()) {
            throw new BusinessException(CoreMessageCode.SERVICE_ACCESS_DENIED);
        }
        List<PermissionDto> permissionDtos = permissionMapper.prosToDtos(permissionRepository.getAllPermissionByUserId(user.get().getId()));
        String refreshToken = jwtService.refreshToken(token, user.get().getId(), user.get().getUsername(), permissionDtos);
        userInfoVo.setAccessToken(refreshToken);
        return userInfoVo;
    }

}

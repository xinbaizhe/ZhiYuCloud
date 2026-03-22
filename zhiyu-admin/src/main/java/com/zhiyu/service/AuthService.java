package com.zhiyu.service;

import com.zhiyu.common.dto.LoginDTO;
import com.zhiyu.common.dto.RegisterDTO;
import com.zhiyu.common.dto.UserInfoDTO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginResult login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 获取用户信息
     */
    UserInfoDTO getUserInfo(String username);

    /**
     * 刷新Token
     */
    LoginResult refreshToken(String oldToken);

    /**
     * 登录结果
     */
    record LoginResult(
        String token,
        String tokenType,
        Long expiresIn,
        UserInfoDTO userInfo
    ) {}
}

package com.zhiyu.controller;

import com.zhiyu.common.annotation.OperLog;
import com.zhiyu.common.result.Result;
import com.zhiyu.common.dto.LoginDTO;
import com.zhiyu.common.dto.RegisterDTO;
import com.zhiyu.common.dto.UserInfoDTO;
import com.zhiyu.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器 - 登录/注册/登出
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户登录、注册、登出接口")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @OperLog(value = "用户登录", module = "认证管理", logParams = true, logBody = false)
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    public Result<AuthService.LoginResult> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("用户登录: {}", loginDTO.getUsername());
        AuthService.LoginResult result = authService.login(loginDTO);
        return Result.success(result);
    }

    @PostMapping("/register")
    @OperLog(value = "用户注册", module = "认证管理", logBody = true)
    @Operation(summary = "用户注册", description = "新用户注册")
    public Result<String> register(@Valid @RequestBody RegisterDTO registerDTO) {
        log.info("用户注册: {}", registerDTO.getUsername());
        authService.register(registerDTO);
        return Result.success("注册成功");
    }

    @PostMapping("/logout")
    @OperLog(value = "用户登出", module = "认证管理")
    @Operation(summary = "用户登出", description = "退出登录，使Token失效")
    public Result<String> logout(HttpServletRequest request) {
        String token = extractToken(request);
        log.info("用户登出, token: {}", token);
        authService.logout(token);
        return Result.success("登出成功");
    }

    @GetMapping("/userinfo")
    @OperLog(value = "获取用户信息", module = "认证管理")
    @Operation(summary = "获取当前用户信息", description = "获取登录用户的信息和权限")
    public Result<UserInfoDTO> getUserInfo(Authentication authentication) {
        UserInfoDTO userInfo = authService.getUserInfo(authentication.getName());
        return Result.success(userInfo);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新Token", description = "刷新当前用户的JWT Token")
    public Result<AuthService.LoginResult> refreshToken(HttpServletRequest request) {
        String token = extractToken(request);
        AuthService.LoginResult result = authService.refreshToken(token);
        return Result.success(result);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}

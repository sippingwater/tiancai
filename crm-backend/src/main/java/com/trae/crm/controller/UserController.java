package com.trae.crm.controller;

import com.trae.crm.common.Result;
import com.trae.crm.dto.LoginDTO;
import com.trae.crm.dto.RegisterDTO;
import com.trae.crm.service.UserService;
import com.trae.crm.vo.LoginVO;
import com.trae.crm.vo.RegisterVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户注册与登录接口。
 * 当前阶段不提供任何用户管理接口。
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册。
     */
    @PostMapping("/register")
    public Result<RegisterVO> register(@Validated @RequestBody RegisterDTO registerDTO) {
        return Result.success("注册成功", userService.register(registerDTO));
    }

    /**
     * 用户登录，校验账号密码并返回 JWT 与权限信息。
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        return Result.success("登录成功", userService.login(loginDTO));
    }
}

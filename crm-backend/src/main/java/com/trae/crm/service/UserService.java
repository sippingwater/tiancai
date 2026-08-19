package com.trae.crm.service;

import com.trae.crm.dto.LoginDTO;
import com.trae.crm.dto.RegisterDTO;
import com.trae.crm.vo.LoginVO;
import com.trae.crm.vo.RegisterVO;

/**
 * 用户注册服务。
 */
public interface UserService {

    /**
     * 注册新用户。
     *
     * @param registerDTO 注册信息
     * @return 脱敏后的注册结果
     */
    RegisterVO register(RegisterDTO registerDTO);

    /**
     * 校验用户凭据并加载角色权限。
     *
     * @param loginDTO 登录信息
     * @return 登录 token、用户信息与权限集合
     */
    LoginVO login(LoginDTO loginDTO);
}

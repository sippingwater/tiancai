package com.trae.crm.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 登录成功响应，包含 JWT、脱敏用户信息及权限集合。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    private String token;
    private Long userId;
    private String name;
    private String email;
    private String company;
    private String phone;
    private List<PermVO> perms;
}

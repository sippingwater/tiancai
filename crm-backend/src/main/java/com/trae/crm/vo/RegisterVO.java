package com.trae.crm.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 注册成功响应，不包含密码等敏感字段。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterVO {

    private Long userId;
    private String name;
    private String email;
}

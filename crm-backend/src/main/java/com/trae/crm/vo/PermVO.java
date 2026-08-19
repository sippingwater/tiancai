package com.trae.crm.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录用户权限信息，仅返回前端鉴权需要的名称和访问地址。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermVO {

    private String name;
    private String url;
}

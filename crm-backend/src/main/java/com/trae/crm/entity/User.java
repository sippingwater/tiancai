package com.trae.crm.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * users 表实体，仅用于持久化层，不直接返回前端。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String email;
    private String password;
    private String name;
    private String company;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

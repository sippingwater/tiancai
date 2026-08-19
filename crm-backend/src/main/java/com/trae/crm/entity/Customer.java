package com.trae.crm.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * customers 表持久化实体，仅在后端数据访问层内部使用。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private Long id;
    private String name;
    private String company;
    private String email;
    private String phone;
    private String status;
    private BigDecimal totalSales;
    private Integer points;
    private Long version;
    private LocalDate lastContact;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

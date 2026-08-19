package com.trae.crm.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 客户接口响应对象，禁止直接向前端暴露 Customer Entity。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerVO {

    private Long id;
    private String name;
    private String company;
    private String email;
    private String phone;
    private String status;
    private BigDecimal totalSales;
    private Integer points;
    private LocalDate lastContact;
}

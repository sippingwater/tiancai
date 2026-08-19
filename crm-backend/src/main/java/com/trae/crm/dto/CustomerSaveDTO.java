package com.trae.crm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增、编辑客户共用请求对象。
 */
@Data
public class CustomerSaveDTO {

    @NotBlank(message = "客户姓名不能为空")
    @Size(max = 100, message = "客户姓名不能超过100个字符")
    private String name;

    @NotBlank(message = "公司不能为空")
    @Size(max = 200, message = "公司不能超过200个字符")
    private String company;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 255, message = "邮箱不能超过255个字符")
    private String email;

    @NotBlank(message = "电话不能为空")
    @Size(max = 20, message = "电话不能超过20个字符")
    @Pattern(regexp = "^[0-9+()\\-\\s]{6,20}$", message = "电话格式不正确")
    private String phone;

    @NotBlank(message = "客户状态不能为空")
    @Pattern(regexp = "^(active|potential)$", message = "客户状态只能是活跃或潜在")
    private String status = "potential";

    @NotNull(message = "累计销售额不能为空")
    @DecimalMin(value = "0.00", message = "累计销售额不能小于0")
    @Digits(integer = 13, fraction = 2, message = "累计销售额最多13位整数和2位小数")
    private BigDecimal totalSales = BigDecimal.ZERO;

    @NotNull(message = "积分不能为空")
    @Min(value = 0, message = "积分不能小于0")
    private Integer points = 0;

    @NotNull(message = "最后联系日期不能为空")
    @PastOrPresent(message = "最后联系日期不能大于当前日期")
    private LocalDate lastContact;
}

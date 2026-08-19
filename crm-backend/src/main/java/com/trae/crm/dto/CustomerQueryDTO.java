package com.trae.crm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 客户多条件分页查询参数。
 */
@Data
public class CustomerQueryDTO {

    @Size(max = 255, message = "搜索关键字不能超过255个字符")
    private String keyword;

    @Min(value = 1, message = "页码必须大于等于1")
    private int pageNum = 1;

    @Min(value = 1, message = "每页条数必须大于等于1")
    @Max(value = 100, message = "每页条数不能超过100")
    private int pageSize = 10;
}

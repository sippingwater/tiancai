package com.trae.crm.controller;

import com.trae.crm.common.PageResult;
import com.trae.crm.common.Result;
import com.trae.crm.dto.CustomerQueryDTO;
import com.trae.crm.dto.CustomerSaveDTO;
import com.trae.crm.service.CustomerService;
import com.trae.crm.vo.CustomerVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户管理接口。
 */
@Validated
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public Result<PageResult<CustomerVO>> page(@Valid CustomerQueryDTO queryDTO) {
        return Result.success("查询客户成功", customerService.page(queryDTO));
    }

    @PostMapping
    public Result<CustomerVO> create(@Valid @RequestBody CustomerSaveDTO saveDTO) {
        return Result.success("新增客户成功", customerService.create(saveDTO));
    }

    @PutMapping("/{id}")
    public Result<CustomerVO> update(
            @Positive(message = "客户ID必须大于0") @PathVariable Long id,
            @Valid @RequestBody CustomerSaveDTO saveDTO
    ) {
        return Result.success("编辑客户成功", customerService.update(id, saveDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@Positive(message = "客户ID必须大于0") @PathVariable Long id) {
        customerService.delete(id);
        return Result.success("删除客户成功", null);
    }
}

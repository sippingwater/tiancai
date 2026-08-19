package com.trae.crm.service;

import com.trae.crm.common.PageResult;
import com.trae.crm.dto.CustomerQueryDTO;
import com.trae.crm.dto.CustomerSaveDTO;
import com.trae.crm.vo.CustomerVO;

/**
 * 客户管理服务。
 */
public interface CustomerService {

    PageResult<CustomerVO> page(CustomerQueryDTO queryDTO);

    CustomerVO create(CustomerSaveDTO saveDTO);

    CustomerVO update(Long id, CustomerSaveDTO saveDTO);

    void delete(Long id);
}

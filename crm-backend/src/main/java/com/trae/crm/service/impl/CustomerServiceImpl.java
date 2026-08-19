package com.trae.crm.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.trae.crm.common.PageResult;
import com.trae.crm.dto.CustomerQueryDTO;
import com.trae.crm.dto.CustomerSaveDTO;
import com.trae.crm.entity.Customer;
import com.trae.crm.exception.BusinessException;
import com.trae.crm.mapper.CustomerMapper;
import com.trae.crm.service.CustomerService;
import com.trae.crm.vo.CustomerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 客户管理服务实现。
 */
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResult<CustomerVO> page(CustomerQueryDTO queryDTO) {
        queryDTO.setKeyword(normalizeKeyword(queryDTO.getKeyword()));
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        try {
            List<CustomerVO> customers = customerMapper.selectPage(queryDTO);
            return PageResult.from(new PageInfo<>(customers));
        } finally {
            PageHelper.clearPage();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerVO create(CustomerSaveDTO saveDTO) {
        String email = normalizeEmail(saveDTO.getEmail());
        ensureEmailAvailable(email, null);

        Customer customer = buildCustomer(saveDTO, email);
        try {
            if (customerMapper.insert(customer) != 1) {
                throw new BusinessException("500", "新增客户失败，请稍后重试");
            }
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("409", "客户邮箱已存在");
        }
        return requireCustomerVO(customer.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerVO update(Long id, CustomerSaveDTO saveDTO) {
        Customer existingCustomer = customerMapper.selectActiveByIdForUpdate(id);
        if (existingCustomer == null) {
            throw new BusinessException("404", "客户不存在或已删除");
        }

        String email = normalizeEmail(saveDTO.getEmail());
        ensureEmailAvailable(email, id);
        Customer customer = buildCustomer(saveDTO, email);
        customer.setId(id);

        try {
            if (customerMapper.update(customer) != 1) {
                throw new BusinessException("500", "编辑客户失败，请稍后重试");
            }
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("409", "客户邮箱已存在");
        }
        return requireCustomerVO(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer customer = customerMapper.selectActiveByIdForUpdate(id);
        if (customer == null) {
            throw new BusinessException("404", "客户不存在或已删除");
        }
        if (customerMapper.countOpportunitiesByCustomerId(id) > 0) {
            throw new BusinessException("409", "该客户存在关联商机，禁止删除");
        }
        if (customerMapper.softDelete(id) != 1) {
            throw new BusinessException("500", "删除客户失败，请稍后重试");
        }
    }

    private void ensureEmailAvailable(String email, Long excludeId) {
        if (customerMapper.countByEmail(email, excludeId) > 0) {
            throw new BusinessException("409", "客户邮箱已存在");
        }
    }

    private CustomerVO requireCustomerVO(Long id) {
        CustomerVO customerVO = customerMapper.selectVOById(id);
        if (customerVO == null) {
            throw new BusinessException("500", "客户数据读取失败");
        }
        return customerVO;
    }

    private Customer buildCustomer(CustomerSaveDTO saveDTO, String email) {
        return Customer.builder()
                .name(saveDTO.getName().trim())
                .company(saveDTO.getCompany().trim())
                .email(email)
                .phone(saveDTO.getPhone().trim())
                .status(saveDTO.getStatus())
                .totalSales(saveDTO.getTotalSales())
                .points(saveDTO.getPoints())
                .lastContact(saveDTO.getLastContact())
                .build();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }
}

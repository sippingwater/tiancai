package com.trae.crm.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.trae.crm.common.PageResult;
import com.trae.crm.dto.CustomerQueryDTO;
import com.trae.crm.dto.CustomerSaveDTO;
import com.trae.crm.entity.Customer;
import com.trae.crm.exception.BusinessException;
import com.trae.crm.mapper.CustomerMapper;
import com.trae.crm.vo.CustomerVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 客户管理服务单元测试。
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @AfterEach
    void clearPageHelperContext() {
        PageHelper.clearPage();
    }

    @Test
    void shouldPageCustomersAndNormalizeKeyword() {
        CustomerQueryDTO queryDTO = new CustomerQueryDTO();
        queryDTO.setKeyword("  华为  ");
        queryDTO.setPageSize(5);
        Page<CustomerVO> page = new Page<>(1, 5);
        page.setTotal(1L);
        page.add(customerVO(1L));
        when(customerMapper.selectPage(queryDTO)).thenReturn(page);

        PageResult<CustomerVO> result = customerService.page(queryDTO);

        assertEquals("华为", queryDTO.getKeyword());
        assertEquals(1L, result.getTotal());
        assertEquals(5, result.getPageSize());
        assertEquals("李明", result.getList().get(0).getName());
        verify(customerMapper).selectPage(queryDTO);
    }

    @Test
    void shouldCreateCustomerAndReturnCustomerVO() {
        CustomerSaveDTO saveDTO = customerSaveDTO();
        CustomerVO expected = customerVO(10L);
        when(customerMapper.countByEmail("liming@huawei.com", null)).thenReturn(0L);
        when(customerMapper.insert(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId(10L);
            return 1;
        });
        when(customerMapper.selectVOById(10L)).thenReturn(expected);

        CustomerVO result = customerService.create(saveDTO);

        assertEquals(expected, result);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerMapper).insert(captor.capture());
        assertEquals("李明", captor.getValue().getName());
        assertEquals("liming@huawei.com", captor.getValue().getEmail());
        assertEquals(LocalDate.of(2026, 5, 20), captor.getValue().getLastContact());
    }

    @Test
    void shouldUpdateExistingCustomer() {
        CustomerSaveDTO saveDTO = customerSaveDTO();
        Customer existing = Customer.builder().id(7L).status("active").build();
        CustomerVO expected = customerVO(7L);
        when(customerMapper.selectActiveByIdForUpdate(7L)).thenReturn(existing);
        when(customerMapper.countByEmail("liming@huawei.com", 7L)).thenReturn(0L);
        when(customerMapper.update(any(Customer.class))).thenReturn(1);
        when(customerMapper.selectVOById(7L)).thenReturn(expected);

        CustomerVO result = customerService.update(7L, saveDTO);

        assertEquals(expected, result);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerMapper).update(captor.capture());
        assertEquals(7L, captor.getValue().getId());
    }

    @Test
    void shouldRejectDuplicateCustomerEmail() {
        CustomerSaveDTO saveDTO = customerSaveDTO();
        when(customerMapper.countByEmail("liming@huawei.com", null)).thenReturn(1L);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.create(saveDTO)
        );

        assertEquals("409", exception.getCode());
        assertEquals("客户邮箱已存在", exception.getMessage());
        verify(customerMapper, never()).insert(any(Customer.class));
    }

    @Test
    void shouldRejectDeleteWhenCustomerHasOpportunities() {
        Customer existing = Customer.builder().id(1L).status("active").build();
        when(customerMapper.selectActiveByIdForUpdate(1L)).thenReturn(existing);
        when(customerMapper.countOpportunitiesByCustomerId(1L)).thenReturn(3L);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.delete(1L)
        );

        assertEquals("409", exception.getCode());
        assertEquals("该客户存在关联商机，禁止删除", exception.getMessage());
        verify(customerMapper, never()).softDelete(1L);
    }

    @Test
    void shouldSoftDeleteCustomerWithoutOpportunities() {
        Customer existing = Customer.builder().id(7L).status("active").build();
        when(customerMapper.selectActiveByIdForUpdate(7L)).thenReturn(existing);
        when(customerMapper.countOpportunitiesByCustomerId(7L)).thenReturn(0L);
        when(customerMapper.softDelete(7L)).thenReturn(1);

        customerService.delete(7L);

        verify(customerMapper).softDelete(7L);
    }

    private CustomerSaveDTO customerSaveDTO() {
        CustomerSaveDTO saveDTO = new CustomerSaveDTO();
        saveDTO.setName(" 李明 ");
        saveDTO.setCompany(" 华为技术有限公司 ");
        saveDTO.setEmail(" LiMing@Huawei.com ");
        saveDTO.setPhone("13911110001");
        saveDTO.setStatus("active");
        saveDTO.setTotalSales(new BigDecimal("580000.00"));
        saveDTO.setPoints(5300);
        saveDTO.setLastContact(LocalDate.of(2026, 5, 20));
        return saveDTO;
    }

    private CustomerVO customerVO(Long id) {
        return new CustomerVO(
                id,
                "李明",
                "华为技术有限公司",
                "liming@huawei.com",
                "13911110001",
                "active",
                new BigDecimal("580000.00"),
                5300,
                LocalDate.of(2026, 5, 20)
        );
    }
}

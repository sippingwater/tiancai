package com.trae.crm.controller;

import com.trae.crm.common.PageResult;
import com.trae.crm.exception.BusinessException;
import com.trae.crm.exception.GlobalExceptionHandler;
import com.trae.crm.service.CustomerService;
import com.trae.crm.vo.CustomerVO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 客户管理接口测试，覆盖统一响应、CustomerVO 与日期校验。
 */
@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CustomerController(customerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(new SpringValidatorAdapter(
                        Validation.buildDefaultValidatorFactory().getValidator()
                ))
                .build();
    }

    @Test
    void shouldReturnCustomerPage() throws Exception {
        when(customerService.page(any())).thenReturn(
                new PageResult<>(1, 5, 1, 1, List.of(customerVO()))
        );

        mockMvc.perform(get("/api/customers")
                        .param("keyword", "华为")
                        .param("pageNum", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("李明"))
                .andExpect(jsonPath("$.data.list[0].lastContact").value("2026-05-20"))
                .andExpect(jsonPath("$.data.list[0].createdAt").doesNotExist());
    }

    @Test
    void shouldCreateCustomerWithLastContact() throws Exception {
        when(customerService.create(any())).thenReturn(customerVO());

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.msg").value("新增客户成功"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.lastContact").value("2026-05-20"));
    }

    @Test
    void shouldUpdateCustomer() throws Exception {
        when(customerService.update(eq(1L), any())).thenReturn(customerVO());

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.msg").value("编辑客户成功"));
    }

    @Test
    void shouldRejectFutureLastContact() throws Exception {
        String futureRequest = validRequestBody().replace("2026-05-20", "2999-01-01");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(futureRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.msg").value("最后联系日期不能大于当前日期"));

        verifyNoInteractions(customerService);
    }

    @Test
    void shouldReturnBusinessErrorWhenOpportunityBlocksDelete() throws Exception {
        doThrow(new BusinessException("409", "该客户存在关联商机，禁止删除"))
                .when(customerService).delete(1L);

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("409"))
                .andExpect(jsonPath("$.msg").value("该客户存在关联商机，禁止删除"));
    }

    private CustomerVO customerVO() {
        return new CustomerVO(
                1L,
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

    private String validRequestBody() {
        return """
                {
                  "name": "李明",
                  "company": "华为技术有限公司",
                  "email": "liming@huawei.com",
                  "phone": "13911110001",
                  "status": "active",
                  "totalSales": 580000.00,
                  "points": 5300,
                  "lastContact": "2026-05-20"
                }
                """;
    }
}

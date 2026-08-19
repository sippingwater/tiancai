package com.trae.crm.controller;

import com.trae.crm.exception.GlobalExceptionHandler;
import com.trae.crm.service.UserService;
import com.trae.crm.vo.LoginVO;
import com.trae.crm.vo.PermVO;
import com.trae.crm.vo.RegisterVO;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户注册接口测试，覆盖统一响应结构与 DTO 参数校验。
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(new SpringValidatorAdapter(
                        Validation.buildDefaultValidatorFactory().getValidator()
                ))
                .build();
    }

    @Test
    void shouldReturnSuccessResult() throws Exception {
        when(userService.register(any()))
                .thenReturn(new RegisterVO(9L, "测试用户", "new.user@example.com"));

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.msg").value("注册成功"))
                .andExpect(jsonPath("$.data.userId").value(9))
                .andExpect(jsonPath("$.data.email").value("new.user@example.com"));
    }

    @Test
    void shouldRejectInvalidEmailBeforeCallingService() throws Exception {
        String requestBody = validRequestBody().replace("new.user@example.com", "wrong-email");

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.msg").value("邮箱格式不正确"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnLoginResult() throws Exception {
        when(userService.login(any())).thenReturn(new LoginVO(
                "jwt-token",
                8L,
                "销售用户",
                "sales@example.com",
                "测试科技",
                "13800138000",
                List.of(new PermVO("客户查看", "/api/customers"))
        ));

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "sales@example.com",
                                  "password": "123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.msg").value("登录成功"))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.perms[0].url").value("/api/customers"));
    }

    @Test
    void shouldRejectInvalidLoginEmailBeforeCallingService() throws Exception {
        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "wrong-email",
                                  "password": "123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.msg").value("邮箱格式不正确"));

        verifyNoInteractions(userService);
    }

    private String validRequestBody() {
        return """
                {
                  "name": "测试用户",
                  "email": "new.user@example.com",
                  "company": "测试科技有限公司",
                  "phone": "13800138000",
                  "password": "123456",
                  "confirmPassword": "123456"
                }
                """;
    }
}

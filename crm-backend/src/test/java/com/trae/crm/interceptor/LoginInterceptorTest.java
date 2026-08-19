package com.trae.crm.interceptor;

import com.trae.crm.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录拦截器测试，覆盖白名单、缺失 token、无效 token 与身份透传。
 */
@ExtendWith(MockitoExtension.class)
class LoginInterceptorTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private LoginInterceptor loginInterceptor;
    private StringWriter responseBody;

    @BeforeEach
    void setUp() {
        loginInterceptor = new LoginInterceptor(jwtUtil);
        responseBody = new StringWriter();
    }

    @Test
    void shouldAllowLoginWhiteListWithoutToken() throws Exception {
        when(request.getMethod()).thenReturn("POST");
        when(request.getRequestURI()).thenReturn("/api/user/login");

        assertTrue(loginInterceptor.preHandle(request, response, new Object()));
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/customers");
        when(request.getHeader("token")).thenReturn(null);

        assertFalse(loginInterceptor.preHandle(request, response, new Object()));
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        assertTrue(responseBody.toString().contains("未登录，请先登录"));
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {
        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/customers");
        when(request.getHeader("token")).thenReturn("invalid-token");
        when(jwtUtil.validateToken("invalid-token")).thenReturn(false);

        assertFalse(loginInterceptor.preHandle(request, response, new Object()));
        assertTrue(responseBody.toString().contains("登录已过期，请重新登录"));
    }

    @Test
    void shouldSetIdentityAttributesForValidToken() throws Exception {
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/customers");
        when(request.getHeader("token")).thenReturn("valid-token");
        when(jwtUtil.validateToken("valid-token")).thenReturn(true);
        when(jwtUtil.getUserIdFromToken("valid-token")).thenReturn(8L);
        when(jwtUtil.getEmailFromToken("valid-token")).thenReturn("sales@example.com");

        assertTrue(loginInterceptor.preHandle(request, response, new Object()));
        verify(request).setAttribute("userId", 8L);
        verify(request).setAttribute("email", "sales@example.com");
    }
}

package com.trae.crm.interceptor;

import com.trae.crm.common.Result;
import com.trae.crm.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * 登录拦截器，校验请求头 token 并向当前请求写入用户身份。
 */
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private static final String TOKEN_HEADER = "token";
    private static final Set<String> WHITE_LIST = Set.of(
            "/api/user/register",
            "/api/user/login"
    );

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod())
                || WHITE_LIST.contains(request.getRequestURI())) {
            return true;
        }

        String token = request.getHeader(TOKEN_HEADER);
        if (token == null || token.isBlank()) {
            writeUnauthorized(response, "未登录，请先登录");
            return false;
        }

        if (!jwtUtil.validateToken(token)) {
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
        request.setAttribute("email", jwtUtil.getEmailFromToken(token));
        return true;
    }

    /**
     * 拦截器位于 Controller 之前，需要在此直接输出统一 401 响应。
     */
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        Result<Void> result = Result.unauthorized(message);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                "{\"code\":\"" + result.getCode()
                        + "\",\"msg\":\"" + result.getMsg()
                        + "\",\"data\":null}"
        );
    }
}

package com.trae.crm.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JWT 生成、解析与签名校验测试。
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(
                jwtUtil,
                "secret",
                "crm-jwt-secret-key-2026-very-long-enough"
        );
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    void shouldGenerateAndParseToken() {
        String token = jwtUtil.generateToken(8L, "sales@example.com");

        assertTrue(jwtUtil.validateToken(token));
        assertEquals(8L, jwtUtil.getUserIdFromToken(token));
        assertEquals("sales@example.com", jwtUtil.getEmailFromToken(token));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
    }
}

package com.trae.crm.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类，统一负责 token 的生成、解析与有效性校验。
 */
@Component
public class JwtUtil {

    private static final String USER_ID_CLAIM = "userId";
    private static final String EMAIL_CLAIM = "email";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 生成包含用户身份信息的 JWT。
     */
    public String generateToken(Long userId, String email) {
        Date issuedAt = new Date();
        Date expirationAt = new Date(issuedAt.getTime() + expiration);

        return Jwts.builder()
                .claim(USER_ID_CLAIM, userId)
                .claim(EMAIL_CLAIM, email)
                .issuedAt(issuedAt)
                .expiration(expirationAt)
                .signWith(signingKey())
                .compact();
    }

    /**
     * 校验签名并解析 token 声明；无效或过期 token 会抛出 JwtException。
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 判断 token 是否签名正确且仍在有效期内。
     */
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    /**
     * 从 token 中获取用户主键。
     */
    public Long getUserIdFromToken(String token) {
        Object userId = parseToken(token).get(USER_ID_CLAIM);
        if (userId instanceof Number number) {
            return number.longValue();
        }
        return Long.valueOf(String.valueOf(userId));
    }

    /**
     * 从 token 中获取用户邮箱。
     */
    public String getEmailFromToken(String token) {
        return parseToken(token).get(EMAIL_CLAIM, String.class);
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}

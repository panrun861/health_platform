package com.pariys.HealthPlatform.framework.starter.jwttokenmanager.toolkit;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;


/**
 * JWT 工具类
 */
@Slf4j
public final class JWTUtil {

    private static final long EXPIRATION = 86400L;
    public static final String SECRET = "SecretKey039245678901232039487623456783092349288901402967890140939827";
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /**
     * 生成用户 Token
     *
     * @param userId 用户ID
     * @return 用户访问 Token
     */
    public static String generateAccessToken(String userId) {
        return Jwts.builder()
                .subject(userId)                        // sub 主题 用户ID
                .issuedAt(new Date())                   // iat 签发时间
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION * 1000))   // exp 过期时间
                .signWith(SECRET_KEY, Jwts.SIG.HS512)   // 设置签名
                .compact();
    }

    /**
     * 解析用户 Token
     *
     * @param jwtToken 用户访问 Token
     * @return 用户信息
     */
    public static Boolean parseJwtToken(String jwtToken) {
        if (StringUtils.hasText(jwtToken)) {
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(SECRET_KEY)
                        .build()
                        .parseSignedClaims(jwtToken)
                        .getPayload();

                Date expiration = claims.getExpiration();
                if (expiration.after(new Date())) {
                    return true;
                }
            } catch (Exception e) {
                log.error("JWT Token解析失败，请检查");
                return false;
            }
        }
        return false;
    }
}
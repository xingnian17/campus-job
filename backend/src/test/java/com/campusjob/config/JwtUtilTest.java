package com.campusjob.config;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * JWT 签发与密码指纹：改密码后旧令牌失效的依据
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    /** 演示库里 123456 的 BCrypt 密文 */
    private static final String PWD_123456 = "$2a$10$mCGP090/ap5q147i/AaAhu6aJ/Hva.gbqfdq1JamLp7PLNQ236Tfi";
    /** 另一个密码的密文，模拟改密码之后的值 */
    private static final String PWD_CHANGED = "$2a$10$abcdefghijklmnopqrstuvabcdefghijklmnopqrstuvabcdefghi";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "campus-job-test-secret-key-must-be-32-bytes");
        ReflectionTestUtils.setField(jwtUtil, "expireHours", 24L);
    }

    @Test
    @DisplayName("签发的令牌能解析出 userId、role 与密码指纹")
    void createAndParse() {
        String token = jwtUtil.createToken(18L, 1, PWD_123456);
        Claims claims = jwtUtil.parse(token);
        assertEquals("18", claims.getSubject());
        assertEquals(1, claims.get("role", Integer.class));
        assertEquals(JwtUtil.fingerprint(PWD_123456), claims.get("pv", String.class));
    }

    @Test
    @DisplayName("改密码后令牌里的指纹与当前密码不一致，应判定失效")
    void tokenInvalidAfterPasswordChange() {
        String token = jwtUtil.createToken(18L, 1, PWD_123456);
        Claims claims = jwtUtil.parse(token);
        String pv = claims.get("pv", String.class);
        assertNotEquals(pv, JwtUtil.fingerprint(PWD_CHANGED));
    }

    @Test
    @DisplayName("同一密文指纹稳定，不同密文指纹不同")
    void fingerprintStable() {
        assertEquals(JwtUtil.fingerprint(PWD_123456), JwtUtil.fingerprint(PWD_123456));
        assertNotEquals(JwtUtil.fingerprint(PWD_123456), JwtUtil.fingerprint(PWD_CHANGED));
        assertEquals(16, JwtUtil.fingerprint(PWD_123456).length());
    }

    @Test
    @DisplayName("篡改过的令牌解析为 null")
    void tamperedToken() {
        String token = jwtUtil.createToken(18L, 1, PWD_123456);
        assertNull(jwtUtil.parse(token + "x"));
    }
}

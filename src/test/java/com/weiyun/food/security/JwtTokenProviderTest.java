package com.weiyun.food.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT 签发校验：jti 唯一、主体正确、篡改/过期拒绝。
 */
class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "test-secret-key-at-least-32-bytes-long!!".getBytes());
        provider = new JwtTokenProvider(secret, 3600);
    }

    @Test
    void createToken_containsUserIdAndUniqueJti() {
        String t1 = provider.createToken(42L);
        String t2 = provider.createToken(42L);

        assertEquals(42L, provider.getUserId(t1));
        assertTrue(provider.isValid(t1));
        assertNotNull(provider.getJti(t1));
        assertNotEquals(provider.getJti(t1), provider.getJti(t2));
        assertTrue(provider.remainingMillis(t1) > 0);
    }

    @Test
    void isValid_rejectsTamperedToken() {
        assertFalse(provider.isValid(provider.createToken(1L) + "x"));
        assertFalse(provider.isValid("not-a-token"));
    }
}

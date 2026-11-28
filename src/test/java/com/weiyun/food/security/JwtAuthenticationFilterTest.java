package com.weiyun.food.security;

import com.weiyun.food.common.config.RedisKeyUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 过滤器单测：正常 token 注入认证；黑名单 token 不注入。
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenProvider tokenProvider;
    @Mock
    private StringRedisTemplate redis;

    private final RedisKeyUtil keyUtil = new RedisKeyUtil();
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(tokenProvider, redis, keyUtil);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validTokenNotBlacklisted_setsAuthentication() throws Exception {
        when(tokenProvider.isValid("tk")).thenReturn(true);
        when(tokenProvider.getJti("tk")).thenReturn("jti-1");
        when(redis.hasKey(keyUtil.getJwtBlacklistKey("jti-1"))).thenReturn(false);
        when(tokenProvider.getUserId("tk")).thenReturn(7L);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer tk");
        filter.doFilter(req, new MockHttpServletResponse(), new MockFilterChain());

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(7L, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @Test
    void blacklistedToken_skipsAuthentication() throws Exception {
        when(tokenProvider.isValid("tk")).thenReturn(true);
        when(tokenProvider.getJti("tk")).thenReturn("jti-2");
        when(redis.hasKey(keyUtil.getJwtBlacklistKey("jti-2"))).thenReturn(true);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer tk");
        filter.doFilter(req, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(tokenProvider, never()).getUserId(anyString());
    }
}

package com.weiyun.food.user.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weiyun.food.common.config.RedisKeyUtil;
import com.weiyun.food.common.exception.BizException;
import com.weiyun.food.security.JwtTokenProvider;
import com.weiyun.food.user.dto.LoginRequest;
import com.weiyun.food.user.dto.RegisterRequest;
import com.weiyun.food.user.entity.User;
import com.weiyun.food.user.mapper.UserMapper;
import com.weiyun.food.user.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 认证服务单元测试：验证 BCrypt 加密、重复注册拦截、密码校验。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private AuthService authService;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RedisKeyUtil keyUtil = new RedisKeyUtil();

    @BeforeEach
    void setUp() {
        authService = new AuthService(userMapper, encoder, jwtTokenProvider,
                redisTemplate, objectMapper, keyUtil);
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void register_encodesPasswordWithBCrypt() {
        when(userMapper.selectByUsername("alice")).thenReturn(null);
        RegisterRequest req = new RegisterRequest();
        req.setUsername("alice");
        req.setPassword("secret123");

        authService.register(req);

        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertNotEquals("secret123", saved.getPassword());
        assertTrue(encoder.matches("secret123", saved.getPassword()));
        assertEquals(0, saved.getFan());
        assertEquals(0, saved.getAttention());
    }

    @Test
    void register_rejectsDuplicateUsername() {
        when(userMapper.selectByUsername("alice")).thenReturn(new User());
        RegisterRequest req = new RegisterRequest();
        req.setUsername("alice");
        req.setPassword("secret123");
        assertThrows(BizException.class, () -> authService.register(req));
        verify(userMapper, never()).insert(any());
    }

    @Test
    void login_rejectsWrongPassword() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword(encoder.encode("correct"));
        when(userMapper.selectByUsername("alice")).thenReturn(user);

        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("wrong");
        assertThrows(BizException.class, () -> authService.login(req));
    }

    @Test
    void login_returnsTokenAndCachesUserWithTTL() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setNickname("Alice");
        user.setPassword(encoder.encode("secret123"));
        when(userMapper.selectByUsername("alice")).thenReturn(user);
        when(jwtTokenProvider.createToken(1L)).thenReturn("jwt-token");

        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("secret123");
        LoginVO vo = authService.login(req);

        assertEquals("jwt-token", vo.getToken());
        assertEquals("alice", vo.getUser().getUsername());
        assertEquals("Alice", vo.getUser().getNickname());

        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(valueOperations).set(eq(keyUtil.getUserCacheKey(1L)), captor.capture(), any(Duration.class));
        assertFalse(captor.getValue().contains(user.getPassword()), "缓存 JSON 不得包含 password hash");
        assertFalse(captor.getValue().contains("\"password\""), "缓存 JSON 不得包含 password 字段");
    }

    @Test
    void logout_writesJtiToBlacklistWithRemainingTTL() {
        when(jwtTokenProvider.isValid("jwt-token")).thenReturn(true);
        when(jwtTokenProvider.remainingMillis("jwt-token")).thenReturn(3600_000L);
        when(jwtTokenProvider.getJti("jwt-token")).thenReturn("jti-123");

        authService.logout("jwt-token");

        verify(valueOperations).set(
                eq(keyUtil.getJwtBlacklistKey("jti-123")), eq("1"), eq(Duration.ofMillis(3600_000L)));
    }

    @Test
    void logout_ignoresInvalidToken() {
        when(jwtTokenProvider.isValid("bad")).thenReturn(false);

        authService.logout("bad");

        verify(valueOperations, never()).set(anyString(), anyString(), any(Duration.class));
    }
}

package com.weiyun.food.action.service;

import com.weiyun.food.common.config.RedisKeyUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 行为服务单元测试：验证开关切换、MULTI/EXEC 事务内原子写、TTL 设置、计数。
 */
@ExtendWith(MockitoExtension.class)
class ActionServiceTest {

    @Mock
    private StringRedisTemplate redis;
    @Mock
    private RedisOperations<String, String> operations;
    @Mock
    private ZSetOperations<String, String> zsetOps;
    @Mock
    private ValueOperations<String, String> valueOps;

    private ActionService actionService;
    private final RedisKeyUtil keyUtil = new RedisKeyUtil();

    @BeforeEach
    @SuppressWarnings({"unchecked", "rawtypes"})
    void setUp() {
        actionService = new ActionService(redis, keyUtil);
        lenient().when(redis.opsForZSet()).thenReturn(zsetOps);
        lenient().when(redis.opsForValue()).thenReturn(valueOps);
        lenient().when(operations.opsForZSet()).thenReturn(zsetOps);
        lenient().when(operations.opsForValue()).thenReturn(valueOps);
        lenient().when(operations.expire(anyString(), any(Duration.class))).thenReturn(true);
        lenient().when(operations.exec()).thenReturn(List.of());
        // 让 execute(SessionCallback) 在 mock 的 RedisOperations 上真正跑一遍事务体
        lenient().when(redis.execute(any(SessionCallback.class))).thenAnswer(inv -> {
            SessionCallback<Object> cb = inv.getArgument(0);
            return cb.execute(operations);
        });
    }

    @Test
    void toggle_like_activatesInsideTransactionWithTTL() {
        when(zsetOps.score(anyString(), anyString())).thenReturn(null);

        int result = actionService.toggle("like", 1L, 1, 100L, 9L);

        assertEquals(1, result);
        verify(operations).multi();
        verify(zsetOps).add(anyString(), eq("1"), anyDouble());
        verify(valueOps).increment(anyString());
        verify(operations, times(3)).expire(anyString(), eq(Duration.ofSeconds(RedisKeyUtil.ACTION_TTL_SECONDS)));
        verify(operations).exec();
    }

    @Test
    void toggle_like_deactivatesInsideTransaction() {
        when(zsetOps.score(anyString(), anyString())).thenReturn(123.0);

        int result = actionService.toggle("like", 1L, 1, 100L, 9L);

        assertEquals(0, result);
        verify(zsetOps).remove(anyString(), eq("1"));
        verify(valueOps).decrement(anyString());
        verify(operations).exec();
    }

    @Test
    void toggle_click_alwaysAddsEvenIfMember() {
        when(zsetOps.score(anyString(), anyString())).thenReturn(123.0);

        int result = actionService.toggle("click", 1L, 1, 100L, 9L);

        assertEquals(1, result);
        verify(zsetOps).add(anyString(), eq("1"), anyDouble());
        verify(valueOps).increment(anyString());
    }

    @Test
    void counts_handleNullRedisValues() {
        when(zsetOps.zCard(anyString())).thenReturn(null);
        when(valueOps.get(anyString())).thenReturn(null);

        assertEquals(0, actionService.entityCount("like", 1, 100L));
        assertEquals(0, actionService.userCount("like", 1L, 1));
        assertEquals(0, actionService.receivedCount("like", 9L));
    }

    @Test
    void entityActors_returnsReverseRange() {
        Set<String> mockSet = Set.of("3", "2", "1");
        when(zsetOps.reverseRange(anyString(), eq(0L), eq(-1L))).thenReturn(mockSet);

        Set<String> actors = actionService.entityActors("like", 1, 100L);

        assertEquals(mockSet, actors);
    }
}

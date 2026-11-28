package com.weiyun.food.user.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weiyun.food.common.config.RedisKeyUtil;
import com.weiyun.food.common.exception.BizException;
import com.weiyun.food.security.JwtTokenProvider;
import com.weiyun.food.user.dto.LoginRequest;
import com.weiyun.food.user.dto.RegisterRequest;
import com.weiyun.food.user.entity.User;
import com.weiyun.food.user.mapper.UserMapper;
import com.weiyun.food.user.vo.LoginVO;
import com.weiyun.food.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 认证服务：BCrypt 注册登录 + JWT 签发 + 用户信息缓存(TTL)。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final RedisKeyUtil keyUtil;

    /** 注册。账号唯一，密码 BCrypt 哈希，初始粉丝/关注为 0。 */
    public void register(RegisterRequest request) {
        if (userMapper.selectByUsername(request.getUsername()) != null) {
            throw new BizException(409, "账号已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null ? request.getUsername() : request.getNickname());
        user.setFan(0);
        user.setAttention(0);
        userMapper.insert(user);
    }

    /** 登录。校验密码、签发 JWT、缓存用户信息。 */
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        cacheUser(user);
        LoginVO vo = new LoginVO();
        vo.setToken(jwtTokenProvider.createToken(user.getId()));
        vo.setUser(toVO(user));
        return vo;
    }

    /** 按 ID 查用户（先缓存后 DB），缓存 1 小时，避免旧版永久缓存。 */
    public User findUserById(long userId) {
        String key = keyUtil.getUserCacheKey(userId);
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, User.class);
            } catch (JsonProcessingException ignored) {
                // 缓存格式异常则回源 DB
            }
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        cacheUser(user);
        return user;
    }

    public UserVO getUserVO(long userId) {
        return toVO(findUserById(userId));
    }

    /** 注销：把 token 的 jti 写入黑名单，TTL 与 token 剩余有效期一致。 */
    public void logout(String token) {
        if (!StringUtils.hasText(token) || !jwtTokenProvider.isValid(token)) {
            return;
        }
        long remain = jwtTokenProvider.remainingMillis(token);
        if (remain <= 0) {
            return;
        }
        redisTemplate.opsForValue().set(
                keyUtil.getJwtBlacklistKey(jwtTokenProvider.getJti(token)), "1", Duration.ofMillis(remain));
    }

    private void cacheUser(User user) {
        String key = keyUtil.getUserCacheKey(user.getId());
        try {
            // 脱敏副本入缓存：password / token 永不落到 Redis，避免 hash 泄露到缓存层
            User safe = new User();
            safe.setId(user.getId());
            safe.setUsername(user.getUsername());
            safe.setNickname(user.getNickname());
            safe.setImage(user.getImage());
            safe.setFan(user.getFan());
            safe.setAttention(user.getAttention());
            safe.setCreateTime(user.getCreateTime());
            String json = objectMapper.writeValueAsString(safe);
            redisTemplate.opsForValue().set(key, json, Duration.ofHours(1));
        } catch (JsonProcessingException ignored) {
            // 缓存失败不影响主流程
        }
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setImage(user.getImage());
        vo.setFan(user.getFan());
        vo.setAttention(user.getAttention());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}

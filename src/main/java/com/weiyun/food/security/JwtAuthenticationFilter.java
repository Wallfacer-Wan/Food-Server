package com.weiyun.food.security;

import com.weiyun.food.common.config.RedisKeyUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 从 Authorization: Bearer &lt;token&gt; 中解析 JWT 并注入 SecurityContext。
 * 注销后 jti 进 Redis 黑名单，命中黑名单的 token 立即失效，补足无状态 JWT 无法吊销的短板。
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtTokenProvider tokenProvider;
    private final StringRedisTemplate redis;
    private final RedisKeyUtil keyUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HEADER);
        if (StringUtils.hasText(header) && header.startsWith(PREFIX)) {
            String token = header.substring(PREFIX.length());
            if (tokenProvider.isValid(token) && !isBlacklisted(token)) {
                Long userId = tokenProvider.getUserId(token);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(userId, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(
                    redis.hasKey(keyUtil.getJwtBlacklistKey(tokenProvider.getJti(token))));
        } catch (Exception e) {
            // Redis 异常时放行校验链，由调用方决定降级策略
            return false;
        }
    }
}

package com.example.boardgames.ratelimit;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class RateLimiter {

    private final StringRedisTemplate redisTemplate;

    public RateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void checkLimit(String key, int limit, Duration window) {
        Boolean createdNow = redisTemplate.opsForValue().setIfAbsent(key, "1", window);

        long count = Boolean.TRUE.equals(createdNow)
                ? 1
                : redisTemplate.opsForValue().increment(key);

        if (count > limit) {
            Long ttl = redisTemplate.getExpire(key);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Превышен лимит: не более " + limit + " операций в минуту. "
                            + "Попробуйте снова через " + (ttl == null ? window.getSeconds() : ttl) + " сек."
            );
        }
    }
}

package com.example.inventoryservice.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final StringRedisTemplate redisTemplate;
    private static final Duration TTL = Duration.ofHours(24);

    /**
     * @return true nếu key chưa được xử lý (lần đầu tiên), false nếu key đã từng xử lý
     */
    public boolean tryProcess(String key) {
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(key, "processed", TTL);
        return Boolean.TRUE.equals(isNew);
    }
}

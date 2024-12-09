package com.example.message.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class TokenService {
    private final RedisTemplate<String, String> redisTemplate;
    public TokenService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveToken(String key, String token, long expirationInSeconds) {
        redisTemplate.opsForValue().set(key, token, Duration.ofSeconds(expirationInSeconds));
    }

    public String getToken(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void deleteToken(String key) {
        redisTemplate.delete(key);
    }

    public void blacklistToken(String token, long expirationInSeconds) {
        String key = "blacklist:" + token;
        saveToken(key, "blacklisted", expirationInSeconds);
    }

    public boolean isTokenBlacklisted(String token) {
        String key = "blacklist:" + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}

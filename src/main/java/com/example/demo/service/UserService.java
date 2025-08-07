package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String USER_CACHE_KEY = "user:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    public User createUser(User user) {
        log.info("Creating user: {}", user.getUsername());
        User savedUser = userRepository.save(user);

        // Cache the user in Redis
        cacheUser(savedUser);

        return savedUser;
    }

    public Optional<User> getUserById(Long id) {
        String cacheKey = USER_CACHE_KEY + id;

        // Try to get from cache first
        String cachedUser = redisTemplate.opsForValue().get(cacheKey);
        if (cachedUser != null) {
            log.info("User found in cache: {}", id);
            try {
                return Optional.of(objectMapper.readValue(cachedUser, User.class));
            } catch (JsonProcessingException e) {
                log.error("Error deserializing user from cache", e);
            }
        }

        // If not in cache, get from database
        log.info("User not in cache, fetching from database: {}", id);
        Optional<User> user = userRepository.findById(id);

        // Cache the user if found
        user.ifPresent(this::cacheUser);

        return user;
    }

    public Optional<User> getUserByUsername(String username) {
        String cacheKey = USER_CACHE_KEY + "username:" + username;

        // Try to get from cache first
        String cachedUser = redisTemplate.opsForValue().get(cacheKey);
        if (cachedUser != null) {
            log.info("User found in cache by username: {}", username);
            try {
                return Optional.of(objectMapper.readValue(cachedUser, User.class));
            } catch (JsonProcessingException e) {
                log.error("Error deserializing user from cache", e);
            }
        }

        // If not in cache, get from database
        log.info("User not in cache, fetching from database by username: {}", username);
        Optional<User> user = userRepository.findByUsername(username);

        // Cache the user if found
        if (user.isPresent()) {
            cacheUser(user.get());
            // Also cache by username
            try {
                String userJson = objectMapper.writeValueAsString(user.get());
                redisTemplate.opsForValue().set(cacheKey, userJson, CACHE_TTL);
            } catch (JsonProcessingException e) {
                log.error("Error caching user by username", e);
            }
        }

        return user;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getActiveUsers() {
        return userRepository.findByIsActive(true);
    }

    public User updateUser(User user) {
        log.info("Updating user: {}", user.getId());
        User updatedUser = userRepository.save(user);

        // Update cache
        cacheUser(updatedUser);

        return updatedUser;
    }

    public void deleteUser(Long id) {
        log.info("Deleting user: {}", id);
        userRepository.deleteById(id);

        // Remove from cache
        String cacheKey = USER_CACHE_KEY + id;
        redisTemplate.delete(cacheKey);
    }

    public Long getActiveUserCount() {
        String cacheKey = "active_user_count";
        String cachedCount = redisTemplate.opsForValue().get(cacheKey);

        if (cachedCount != null) {
            log.info("Active user count found in cache");
            return Long.valueOf(cachedCount);
        }

        log.info("Active user count not in cache, fetching from database");
        Long count = userRepository.countActiveUsers();

        // Cache the count for 5 minutes
        redisTemplate.opsForValue().set(cacheKey, count.toString(), Duration.ofMinutes(5));

        return count;
    }

    private void cacheUser(User user) {
        try {
            String userJson = objectMapper.writeValueAsString(user);
            String cacheKey = USER_CACHE_KEY + user.getId();
            redisTemplate.opsForValue().set(cacheKey, userJson, CACHE_TTL);
            log.info("User cached: {}", user.getId());
        } catch (JsonProcessingException e) {
            log.error("Error caching user", e);
        }
    }

    // Redis utility methods for testing
    public void setRedisValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public String getRedisValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public Boolean testRedisConnection() {
        try {
            redisTemplate.opsForValue().set("test:connection", "success", Duration.ofSeconds(10));
            String result = redisTemplate.opsForValue().get("test:connection");
            return "success".equals(result);
        } catch (Exception e) {
            log.error("Redis connection test failed", e);
            return false;
        }
    }
}

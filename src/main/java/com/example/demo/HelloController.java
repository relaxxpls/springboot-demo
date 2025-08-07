package com.example.demo;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HelloController {

    private final UserService userService;

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from Spring Boott!";
    }

    @GetMapping("/hello/{name}")
    public String helloWithName(@PathVariable String name) {
        return "Hello " + name + " from Spring Boot!";
    }

    @PostMapping("/hello")
    public String createHello(@RequestBody HelloRequest request) {
        return "Hello " + request.getName() + "! You said: " + request.getMessage();
    }

    // Database and Redis Testing Endpoints

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        boolean redisHealthy = userService.testRedisConnection();
        long userCount = userService.getActiveUserCount();

        // If we reach here, DB is working
        Map<String, Object> health = Map.of("status", "UP", "redis", redisHealthy ? "UP" : "DOWN",
                "database", "UP", "activeUsers", userCount);

        return ResponseEntity.ok(health);
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());

        User savedUser = userService.createUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/active")
    public ResponseEntity<List<User>> getActiveUsers() {
        List<User> activeUsers = userService.getActiveUsers();
        return ResponseEntity.ok(activeUsers);
    }

    @GetMapping("/users/search/{username}")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        Optional<User> user = userService.getUserByUsername(username);
        return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Redis Testing Endpoints

    @PostMapping("/redis/set")
    public ResponseEntity<String> setRedisValue(@RequestBody RedisRequest request) {
        userService.setRedisValue(request.getKey(), request.getValue());
        return ResponseEntity.ok("Value set in Redis");
    }

    @GetMapping("/redis/get/{key}")
    public ResponseEntity<String> getRedisValue(@PathVariable String key) {
        String value = userService.getRedisValue(key);
        if (value != null) {
            return ResponseEntity.ok(value);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/redis/test")
    public ResponseEntity<Map<String, Object>> testRedis() {
        boolean isConnected = userService.testRedisConnection();
        Map<String, Object> result = Map.of("connected", isConnected, "message",
                isConnected ? "Redis connection successful" : "Redis connection failed");
        return ResponseEntity.ok(result);
    }

    public static class HelloRequest {
        private String name;
        private String message;

        // Constructors
        public HelloRequest() {}

        public HelloRequest(String name, String message) {
            this.name = name;
            this.message = message;
        }

        // Getters and Setters (similar to NestJS class properties)
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public static class CreateUserRequest {
        private String username;
        private String email;
        private String fullName;

        public CreateUserRequest() {}

        public CreateUserRequest(String username, String email, String fullName) {
            this.username = username;
            this.email = email;
            this.fullName = fullName;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
    }

    public static class RedisRequest {
        private String key;
        private String value;

        public RedisRequest() {}

        public RedisRequest(String key, String value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}

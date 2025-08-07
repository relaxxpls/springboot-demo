package com.example.demo;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api") // Similar to NestJS @Controller('api')
public class HelloController {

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
}

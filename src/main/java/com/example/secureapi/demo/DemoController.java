package com.example.secureapi.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
public class DemoController {

    @GetMapping("/api/public")
    public Map<String, String> publicApi() {
        return Map.of("message", "Public API - không cần login");
    }

    @GetMapping("/api/private")
    public Map<String, String> privateApi(Principal principal) {
        return Map.of(
                "message", "Private API - cần USER hoặc ADMIN",
                "user", principal.getName());
    }

    @GetMapping("/api/admin")
    public Map<String, String> adminApi(Principal principal) {
        return Map.of(
                "message", "Admin API - chỉ ADMIN",
                "user", principal.getName());
    }
}
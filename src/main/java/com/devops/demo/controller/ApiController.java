package com.devops.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ApiController {

    @Value("${app.version:1.0.0}")
    private String appVersion;

    @Value("${app.environment:development}")
    private String environment;

    /** GET / — API info */
    @GetMapping("/")
    public Map<String, String> index() {
        return Map.of(
            "message",     "AWS DevOps Demo API",
            "version",     appVersion,
            "environment", environment
        );
    }

    /** GET /health — polled by the ALB every 30 s */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "healthy"));
    }

    /** GET /items — sample data endpoint */
    @GetMapping("/items")
    public Map<String, Object> items() {
        List<Map<String, Object>> items = List.of(
            Map.of("id", 1, "name", "Item One",   "category", "demo"),
            Map.of("id", 2, "name", "Item Two",   "category", "demo"),
            Map.of("id", 3, "name", "Item Three", "category", "demo")
        );
        return Map.of(
            "items", items,
            "count", items.size()
        );
    }
}

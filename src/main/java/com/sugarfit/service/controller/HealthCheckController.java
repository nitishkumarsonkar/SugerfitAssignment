package com.sugarfit.service.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for health check endpoints.
 * Provides application status information for monitoring and load-balancer integration.
 *
 * Design Note: This controller provides detailed health information that can be consumed
 * by orchestration tools (Kubernetes, ECS) and monitoring systems.
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class HealthCheckController {

    /**
     * Returns the current health status of the application.
     * This endpoint is typically called by load balancers and orchestration platforms.
     *
     * Endpoint: GET /health
     * Response: {"status": "UP", "version": "1.0.0", "timestamp": "2026-01-29T..."}
     *
     * @return response with application health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("Health check requested");

        Map<String, Object> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("version", "1.0.0");
        healthStatus.put("timestamp", System.currentTimeMillis());
        healthStatus.put("service", "service-starter-template");

        return ResponseEntity.ok(healthStatus);
    }
}

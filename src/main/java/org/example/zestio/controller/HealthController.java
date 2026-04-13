package org.example.zestio.controller;

import org.example.zestio.dto.BMIResponse;
import org.example.zestio.dto.HealthResponse;
import org.example.zestio.service.HealthService;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthService service;

    public HealthController(HealthService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public HealthResponse getHealthByUser(@PathVariable Long userId) {
        return service.calculateFromUser(userId);
    }
}
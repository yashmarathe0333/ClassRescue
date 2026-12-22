package com.classrescue.controller;

import com.classrescue.ai.AIParsingService;
import com.classrescue.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final AIParsingService aiParsingService;

    @Value("${classrescue.persistence.mode:in-memory}")
    private String persistenceMode;

    public HealthController(AIParsingService aiParsingService) {
        this.aiParsingService = aiParsingService;
    }

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse(
                "UP",
                "ClassRescue Intelligent Timetable Recovery API",
                true,
                aiParsingService.isLiveAiConfigured(),
                aiParsingService.getActiveModeLabel(),
                persistenceMode,
                Instant.now().toString()
        );
    }
}

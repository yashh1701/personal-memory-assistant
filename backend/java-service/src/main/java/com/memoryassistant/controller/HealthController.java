package com.memoryassistant.controller;

import com.memoryassistant.dto.MessageRequest;
import com.memoryassistant.service.EchoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.memoryassistant.dto.HealthResponse;

@RestController
public class HealthController {

    private final EchoService echoService;

    public HealthController(EchoService echoService) {
        this.echoService = echoService;
    }

    @GetMapping("/api/health")
    public HealthResponse health() {
        return new HealthResponse(
            "UP",
            "memory-assistant-java-service"
        );
    }

    @PostMapping("/api/health")
    public HealthResponse healthPost() {
        return new HealthResponse(
                "POST",
                "memory-assistant-java-service"
        );
    }

    @PostMapping("/api/echo")
    public ResponseEntity<MessageRequest> echo(@Valid @RequestBody MessageRequest request) {
        return ResponseEntity.ok(echoService.echo(request));
    }


    
}

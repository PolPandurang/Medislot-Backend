package com.example.javaDemo.controller;

import com.example.javaDemo.dto.SymptomRequest;
import com.example.javaDemo.dto.SymptomResponse;
import com.example.javaDemo.service.SymptomAgentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class SymptomController {

    private final SymptomAgentService symptomAgentService;

    public SymptomController(
            SymptomAgentService symptomAgentService) {

        this.symptomAgentService = symptomAgentService;
    }

    @PostMapping("/symptom-check")
    public ResponseEntity<SymptomResponse> checkSymptoms(
            @Valid @RequestBody SymptomRequest request) {

        System.out.println("========== AI CONTROLLER REACHED ==========");

        SymptomResponse response =
                symptomAgentService.analyze(request);

        System.out.println("AI SERVICE COMPLETED SUCCESSFULLY");

        return ResponseEntity.ok(response);
    }
}
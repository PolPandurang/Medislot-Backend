package com.example.javaDemo.controller;

import com.example.javaDemo.dto.PatientProfileRequest;
import com.example.javaDemo.dto.PatientProfileResponse;

import com.example.javaDemo.service.PatientService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // GET patient profile
    @GetMapping("/profile")
    public ResponseEntity<PatientProfileResponse> getProfile() {

        return ResponseEntity.ok(
                patientService.getProfile()
        );
    }

    // UPDATE patient profile
    @PutMapping("/profile")
    public ResponseEntity<PatientProfileResponse> updateProfile(
            @RequestBody PatientProfileRequest request) {

        return ResponseEntity.ok(
                patientService.updateProfile(request)
        );
    }
}
package com.example.javaDemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SymptomRequest(

        @NotBlank(message = "Symptoms are required")
        @Size(max = 2000, message = "Symptoms must not exceed 2000 characters")
        String symptoms,

        @NotBlank(message = "Duration is required")
        @Size(max = 100)
        String duration,

        @NotNull(message = "Severity is required")
        Severity severity,

        @Size(max = 1000)
        String additionalInfo

) {

    public enum Severity {
        MILD,
        MODERATE,
        SEVERE
    }
}
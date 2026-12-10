package com.example.javaDemo.dto;

import java.util.List;

public record SymptomResponse(

        Specialty suggestedSpecialty,

        String reason,

        Urgency urgency,

        List<String> warnings,

        String disclaimer

) {

    public enum Specialty {
        GENERAL_PRACTICE,
        CARDIOLOGY,
        NEUROLOGY,
        DERMATOLOGY,
        GASTROENTEROLOGY,
        ORTHOPEDICS,
        ENT,
        PULMONOLOGY,
        OPHTHALMOLOGY,
        GYNECOLOGY,
        UROLOGY,
        PSYCHIATRY,
        ENDOCRINOLOGY,
        PEDIATRICS,
        EMERGENCY_MEDICINE,
        OTHER
    }

    public enum Urgency {
        ROUTINE,
        URGENT,
        EMERGENCY
    }
}
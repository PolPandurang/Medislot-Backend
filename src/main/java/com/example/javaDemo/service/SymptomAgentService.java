package com.example.javaDemo.service;

import com.example.javaDemo.dto.SymptomRequest;
import com.example.javaDemo.dto.SymptomResponse;
import com.example.javaDemo.dto.SymptomResponse.Specialty;
import com.example.javaDemo.dto.SymptomResponse.Urgency;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class SymptomAgentService {

    private final GeminiService geminiService;

    private static final String DISCLAIMER =
            "This is not a medical diagnosis. " +
                    "Consult a qualified healthcare professional.";

    public SymptomAgentService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public SymptomResponse analyze(SymptomRequest request) {

        String symptoms = (
                request.symptoms() + " " +
                        (request.additionalInfo() == null
                                ? ""
                                : request.additionalInfo())
        ).toLowerCase(Locale.ROOT);

        // Emergency safety check before calling Gemini
        if (hasEmergencyWarning(signals(symptoms))) {

            return new SymptomResponse(
                    Specialty.EMERGENCY_MEDICINE,

                    "The reported information includes possible emergency warning signs. This tool cannot safely assess these symptoms online.",

                    Urgency.EMERGENCY,

                    List.of(
                            "Seek emergency medical care immediately.",
                            "Call your local emergency number. In India, call 112.",
                            "Do not delay emergency care while using this application."
                    ),

                    DISCLAIMER
            );
        }

        return geminiService.analyzeSymptoms(request);
    }

    private String signals(String symptoms) {
        return symptoms;
    }

    private boolean hasEmergencyWarning(String symptoms) {

        List<String> emergencyKeywords = List.of(

                "chest pain",
                "chest pressure",
                "severe chest tightness",

                "difficulty breathing",
                "shortness of breath",
                "cannot breathe",
                "can't breathe",

                "face drooping",
                "one-sided weakness",
                "sudden weakness",
                "slurred speech",
                "difficulty speaking",

                "unconscious",
                "not responding",
                "severe bleeding",

                "seizure",
                "throat swelling",
                "swelling of tongue",

                "suicidal thoughts",
                "want to kill myself"
        );

        return emergencyKeywords.stream()
                .anyMatch(symptoms::contains);
    }
}

package com.example.javaDemo.service;

import com.example.javaDemo.dto.PatientProfileRequest;
import com.example.javaDemo.dto.PatientProfileResponse;

import com.example.javaDemo.entity.Patient;
import com.example.javaDemo.entity.Role;
import com.example.javaDemo.entity.User;

import com.example.javaDemo.exception.ForbiddenOperationException;
import com.example.javaDemo.exception.ResourceNotFoundException;

import com.example.javaDemo.repository.PatientRepository;
import com.example.javaDemo.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(
            PatientRepository patientRepository,
            UserRepository userRepository) {

        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    // Get currently logged-in patient
    private User getLoggedInPatient() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        if (user.getRole() != Role.PATIENT) {
            throw new ForbiddenOperationException(
                    "Only patients can access this API"
            );
        }

        return user;
    }

    // GET patient profile
    @Transactional(readOnly = true)
    public PatientProfileResponse getProfile() {

        User user = getLoggedInPatient();

        Patient patient = patientRepository.findByUser(user)
                .orElse(null);

        return new PatientProfileResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),

                patient != null ? patient.getFullName() : null,
                patient != null ? patient.getPhone() : null,
                patient != null ? patient.getDateOfBirth() : null,
                patient != null ? patient.getGender() : null,
                patient != null ? patient.getAddress() : null
        );
    }

    // UPDATE patient profile
    @Transactional
    public PatientProfileResponse updateProfile(
            PatientProfileRequest request) {

        User user = getLoggedInPatient();

        Patient patient = patientRepository.findByUser(user)
                .orElseGet(() -> {
                    Patient newPatient = new Patient();
                    newPatient.setUser(user);
                    return newPatient;
                });

        patient.setFullName(request.getFullName());
        patient.setPhone(request.getPhone());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());

        Patient savedPatient = patientRepository.save(patient);

        return new PatientProfileResponse(
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                savedPatient.getFullName(),
                savedPatient.getPhone(),
                savedPatient.getDateOfBirth(),
                savedPatient.getGender(),
                savedPatient.getAddress()
        );
    }
}

package com.example.javaDemo.dto;

import java.time.LocalDate;

public class PatientProfileResponse {

    private String username;
    private String email;
    private String role;

    private String fullName;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;

    public PatientProfileResponse(
            String username,
            String email,
            String role,
            String fullName,
            String phone,
            LocalDate dateOfBirth,
            String gender,
            String address) {

        this.username = username;
        this.email = email;
        this.role = role;
        this.fullName = fullName;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
    }
}
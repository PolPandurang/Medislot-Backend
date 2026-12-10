package com.example.javaDemo.repository;

import com.example.javaDemo.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorRepository
        extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUser_Username(String username);
}
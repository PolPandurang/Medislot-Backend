
package com.example.javaDemo.controller;

import com.example.javaDemo.dto.DoctorRegisterRequest;
import com.example.javaDemo.entity.Doctor;
import com.example.javaDemo.service.DoctorService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> registerDoctor(
            @RequestPart("doctor") String doctorJson,
            @RequestPart("image") MultipartFile image) {

        try {
            ObjectMapper mapper = new ObjectMapper();

            DoctorRegisterRequest request =
                    mapper.readValue(doctorJson, DoctorRegisterRequest.class);

            return ResponseEntity.ok(
                    doctorService.registerDoctor(request, image)
            );

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    // Get all doctors
    @GetMapping
    public ResponseEntity<?> getAllDoctors() {

        return ResponseEntity.ok(doctorService.getAllDoctors());
    }


    // Get specific doctor by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getDoctorById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                doctorService.getDoctorById(id)
        );
    }
}

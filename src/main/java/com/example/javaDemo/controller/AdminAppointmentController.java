package com.example.javaDemo.controller;

import com.example.javaDemo.dto.AppointmentResponse;
import com.example.javaDemo.service.AppointmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentController {

    private final AppointmentService appointmentService;

    public AdminAppointmentController(
            AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>>
    getAllAppointments() {

        List<AppointmentResponse> appointments =
                appointmentService.getAllAppointments()
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }
}
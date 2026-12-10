
package com.example.javaDemo.controller;

import com.example.javaDemo.dto.AppointmentRequest;
import com.example.javaDemo.dto.AppointmentResponse;
import com.example.javaDemo.entity.Appointment;
import com.example.javaDemo.service.AppointmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(
            AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Book appointment
    @PostMapping("/book")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @RequestBody AppointmentRequest request,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.bookAppointment(
                        request,
                        authentication.getName()
                );

        return ResponseEntity.ok(
                new AppointmentResponse(appointment));
    }

    // Get logged-in patient's appointments
    @GetMapping("/my")
    public ResponseEntity<List<AppointmentResponse>>
    getMyAppointments(Authentication authentication) {

        List<AppointmentResponse> appointments =
                appointmentService
                        .getPatientAppointments(authentication.getName())
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Cancel appointment
    @PutMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.cancelAppointment(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(
                new AppointmentResponse(appointment)
        );
    }
}

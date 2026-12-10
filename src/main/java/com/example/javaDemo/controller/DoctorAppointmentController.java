
package com.example.javaDemo.controller;

import com.example.javaDemo.dto.AppointmentResponse;
import com.example.javaDemo.entity.Appointment;
import com.example.javaDemo.service.AppointmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors/appointments")
public class DoctorAppointmentController {

    private final AppointmentService appointmentService;

    public DoctorAppointmentController(
            AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Get logged-in doctor's appointments
    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            Authentication authentication) {

        List<AppointmentResponse> appointments =
                appointmentService
                        .getDoctorAppointments(authentication.getName())
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // Accept appointment
    @PutMapping("/{id}/accept")
    public ResponseEntity<AppointmentResponse> acceptAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.acceptAppointment(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(new AppointmentResponse(appointment));
    }

    // Reject appointment
    @PutMapping("/{id}/reject")
    public ResponseEntity<AppointmentResponse> rejectAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.rejectAppointment(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(new AppointmentResponse(appointment));
    }

    // Complete appointment
    @PutMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        Appointment appointment =
                appointmentService.completeAppointment(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(new AppointmentResponse(appointment));
    }
}

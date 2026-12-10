
package com.example.javaDemo.service;

import com.example.javaDemo.dto.AppointmentRequest;
import com.example.javaDemo.entity.*;
import com.example.javaDemo.exception.BadRequestException;
import com.example.javaDemo.exception.ConflictException;
import com.example.javaDemo.exception.ForbiddenOperationException;
import com.example.javaDemo.exception.ResourceNotFoundException;
import com.example.javaDemo.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public Appointment bookAppointment(
            AppointmentRequest request,
            String username) {

        // Find logged-in patient
        User patient = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        // Verify patient role
        if (patient.getRole() != Role.PATIENT) {
            throw new ForbiddenOperationException(
                    "Only patients can book appointments"
            );
        }

        // Find doctor
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor not found")
                );

        // Validate date and time
        if (request.getAppointmentDate() == null ||
                request.getAppointmentTime() == null) {

            throw new BadRequestException(
                    "Appointment date and time are required"
            );
        }

        LocalDateTime appointmentDateTime =
                LocalDateTime.of(
                        request.getAppointmentDate(),
                        request.getAppointmentTime()
                );

        if (!appointmentDateTime.isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Cannot book an appointment in the past"
            );
        }

        // Check existing appointment
        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndStatusIn(
                                doctor.getId(),
                                request.getAppointmentDate(),
                                request.getAppointmentTime(),
                                List.of(
                                        AppointmentStatus.PENDING,
                                        AppointmentStatus.CONFIRMED
                                )
                        );

        if (alreadyBooked) {
            throw new ConflictException(
                    "This appointment slot is already booked"
            );
        }

        // Create appointment
        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(
                request.getAppointmentDate());
        appointment.setAppointmentTime(
                request.getAppointmentTime());

        // Get fees directly from doctor
        appointment.setAmount(doctor.getFees());

        appointment.setStatus(AppointmentStatus.PENDING);

        return appointmentRepository.save(appointment);
    }

    // Get patient appointments
    public List<Appointment> getPatientAppointments(String username) {

        User patient = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        return appointmentRepository.findByPatient_Id(patient.getId());
    }

    // Cancel appointment
    @Transactional
    public Appointment cancelAppointment(
            Long appointmentId,
            String username) {

        User patient = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        if (patient.getRole() != Role.PATIENT) {
            throw new ForbiddenOperationException(
                    "Only patients can cancel appointments"
            );
        }

        Appointment appointment = appointmentRepository
                .findByIdAndPatient_Id(appointmentId, patient.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        if (appointment.getStatus() != AppointmentStatus.PENDING &&
                appointment.getStatus() != AppointmentStatus.CONFIRMED) {

            throw new BadRequestException(
                    "This appointment cannot be cancelled"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointments of logged-in doctor
    public List<Appointment> getDoctorAppointments(String username) {

        Doctor doctor = doctorRepository.findByUser_Username(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        return appointmentRepository.findByDoctor_Id(doctor.getId());
    }

    // Accept appointment
    @Transactional
    public Appointment acceptAppointment(
            Long appointmentId,
            String username) {

        Doctor doctor = doctorRepository.findByUser_Username(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        Appointment appointment = appointmentRepository
                .findByIdAndDoctor_Id(appointmentId, doctor.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending appointments can be accepted"
            );
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);

        return appointmentRepository.save(appointment);
    }

    // Reject appointment
    @Transactional
    public Appointment rejectAppointment(
            Long appointmentId,
            String username) {

        Doctor doctor = doctorRepository.findByUser_Username(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        Appointment appointment = appointmentRepository
                .findByIdAndDoctor_Id(appointmentId, doctor.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BadRequestException(
                    "Only pending appointments can be rejected"
            );
        }

        appointment.setStatus(AppointmentStatus.REJECTED);

        return appointmentRepository.save(appointment);
    }

    // Complete appointment
    @Transactional
    public Appointment completeAppointment(
            Long appointmentId,
            String username) {

        Doctor doctor = doctorRepository.findByUser_Username(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        Appointment appointment = appointmentRepository
                .findByIdAndDoctor_Id(appointmentId, doctor.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BadRequestException(
                    "Only confirmed appointments can be completed"
            );
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);

        return appointmentRepository.save(appointment);
    }
}

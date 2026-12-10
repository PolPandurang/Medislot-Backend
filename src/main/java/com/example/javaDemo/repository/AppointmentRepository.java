
package com.example.javaDemo.repository;

import com.example.javaDemo.entity.Appointment;
import com.example.javaDemo.entity.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatient_Id(Long patientId);

    List<Appointment> findByDoctor_Id(Long doctorId);

    boolean existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndStatusIn(
            Long doctorId,
            LocalDate date,
            LocalTime time,
            List<AppointmentStatus> statuses
    );
    Optional<Appointment> findByIdAndPatient_Id(
            Long appointmentId,
            Long patientId
    );

    Optional<Appointment> findByIdAndDoctor_Id(
            Long appointmentId,
            Long doctorId
    );


}

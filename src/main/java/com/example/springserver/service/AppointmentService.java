package com.example.springserver.service;

import com.example.springserver.repository.entity.Appointment;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {

    void addAppointment(Long userId, Long clinicId, LocalDateTime appointmentDate, String d);

    Boolean deleteAppointment(Long id);

    List<Appointment> getAllAppointments();

    Appointment getAppointmentById(Long id);


    List<Appointment> getAppointmentsbyUID(Long uid);
}


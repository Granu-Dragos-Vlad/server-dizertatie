package com.example.springserver.controller;

import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.AppointmentDTO;
import com.example.springserver.service.AppointmentService;
import com.example.springserver.service.implementation.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;
    private final EmailService emailService;

    @Autowired
    public AppointmentController(AppointmentService appointmentService, UserRepository userRepository, ClinicRepository clinicRepository, EmailService emailService) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<String> addAppointment(@RequestBody AppointmentDTO appointment) {
        try {

            appointmentService.addAppointment(appointment.getUserId(), appointment.getClinicId(), appointment.getAppointmentDate(), appointment.getDocname());
            emailService.sendBooking(appointment);
            return new ResponseEntity<>("Appointment added successfully", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to add appointment: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAppointment(@PathVariable Long id) {
        try {
            emailService.sendCancel(id);
            Boolean deleted = appointmentService.deleteAppointment(id);
            if (deleted) {
                return new ResponseEntity<>("Appointment deleted successfully", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Appointment not found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete appointment: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/medic/{id}")
    public ResponseEntity<String> deleteMAppointment(@PathVariable Long id) {
        try {
            emailService.sendConfirmation(id);
            Boolean deleted = appointmentService.deleteAppointment(id);
            if (deleted) {
                return new ResponseEntity<>("Appointment deleted successfully", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Appointment not found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete appointment: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(id);
            return new ResponseEntity<>(appointment, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/user/{uid}")
    public ResponseEntity<List<Appointment>> getAppointmentsByUserId(@PathVariable Long uid) {
        List<Appointment> appointments = appointmentService.getAppointmentsbyUID(uid);

        if (appointments.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(appointments);
    }

}


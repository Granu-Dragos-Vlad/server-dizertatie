package com.example.springserver.service.implementation;

import com.example.springserver.exception.AppointmentNotFoundException;
import com.example.springserver.repository.AppointmentRepository;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.AppointmentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, UserRepository userRepository, ClinicRepository clinicRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.clinicRepository = clinicRepository;
    }

    @Override
    public void addAppointment(Long userId, Long clinicId, LocalDateTime appointmentDate, String docname) {
        Optional<User> user = userRepository.findById(userId);
        Optional<Clinic> clinic = clinicRepository.findById(clinicId);

        if (user.isPresent() && clinic.isPresent()) {
            Appointment appointment = new Appointment();
            appointment.setUser(user.get());
            appointment.setClinic(clinic.get());
            appointment.setAppointmentDate(appointmentDate);
            appointment.setDocname(docname);
            appointmentRepository.save(appointment);
        } else {
            throw new AppointmentNotFoundException("User or Clinic not found.");
        }
    }

    @Override
    public Boolean deleteAppointment(Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isPresent()) {
            appointmentRepository.delete(appointment.get());
        } else {
            throw new AppointmentNotFoundException("Appointment not found with id " + id);
        }
        return true;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isPresent()) {
            return appointment.get();
        } else {
            throw new AppointmentNotFoundException("Appointment not found with id " + id);
        }
    }

    @Override
    public List<Appointment> getAppointmentsbyUID(Long uid)
    {
        return appointmentRepository.findByUser_Id(uid);
    }
}


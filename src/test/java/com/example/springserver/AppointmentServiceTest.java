package com.example.springserver;

import com.example.springserver.exception.AppointmentNotFoundException;
import com.example.springserver.repository.AppointmentRepository;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.implementation.AppointmentServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClinicRepository clinicRepository;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private User user;
    private Clinic clinic;
    private Appointment appointment;

    @BeforeEach
    void setup() {
        user = new User("john", "john@example.com", "pass123");
        user.setId(1L);

        clinic = new Clinic();
        clinic.setId(1L);

        appointment = new Appointment();
        appointment.setId(1L);
        appointment.setUser(user);
        appointment.setClinic(clinic);
        appointment.setAppointmentDate(LocalDateTime.of(2025, 1, 1, 10, 0));
        appointment.setDocname("Dr. House");
    }

    @Test
    void addAppointment_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        appointmentService.addAppointment(1L, 1L, appointment.getAppointmentDate(), "Dr. House");

        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void addAppointment_userOrClinicNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        assertThrows(AppointmentNotFoundException.class, () ->
                appointmentService.addAppointment(1L, 1L, appointment.getAppointmentDate(), "Dr. House"));
    }

    @Test
    void deleteAppointment_success() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        boolean result = appointmentService.deleteAppointment(1L);

        assertTrue(result);
        verify(appointmentRepository).delete(appointment);
    }

    @Test
    void deleteAppointment_notFound_throwsException() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AppointmentNotFoundException.class, () ->
                appointmentService.deleteAppointment(1L));
    }

    @Test
    void getAllAppointments_returnsList() {
        when(appointmentRepository.findAll()).thenReturn(List.of(appointment));

        List<Appointment> result = appointmentService.getAllAppointments();

        assertEquals(1, result.size());
        assertEquals("Dr. House", result.get(0).getDocname());
    }

    @Test
    void getAppointmentById_found_returnsAppointment() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        Appointment result = appointmentService.getAppointmentById(1L);

        assertEquals("Dr. House", result.getDocname());
    }

    @Test
    void getAppointmentById_notFound_throwsException() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AppointmentNotFoundException.class, () ->
                appointmentService.getAppointmentById(1L));
    }

    @Test
    void getAppointmentsbyUID_returnsList() {
        when(appointmentRepository.findByUser_Id(1L)).thenReturn(List.of(appointment));

        List<Appointment> result = appointmentService.getAppointmentsbyUID(1L);

        assertEquals(1, result.size());
        assertEquals("Dr. House", result.get(0).getDocname());
    }
}

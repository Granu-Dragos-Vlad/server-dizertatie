package com.example.springserver;

import com.example.springserver.repository.AppointmentRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.AppointmentDTO;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.implementation.EmailService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private EmailService emailService;

    private User user;
    private Appointment appointment;
    private MimeMessage realMimeMessage;

    @BeforeEach
    void setup() {
        user = new User("john", "john@example.com", "pass123");
        user.setId(1L);

        appointment = new Appointment();
        appointment.setId(1L);
        appointment.setUser(user);
        appointment.setDocname("Dr. House");
        appointment.setAppointmentDate(LocalDateTime.now());

        realMimeMessage = new MimeMessage((jakarta.mail.Session) null);
        when(javaMailSender.createMimeMessage()).thenReturn(realMimeMessage);
    }

    @Test
    void sendVerificationCode_returnsCodeAndSendsEmail() throws Exception {
        String code = emailService.sendVerificationCode("john@example.com");

        assertNotNull(code);
        assertEquals(6, code.length());
        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendBooking_sendsEmailToUser() throws Exception {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setUserId(1L);
        dto.setDocname("Dr. Strange");
        dto.setAppointmentDate(LocalDateTime.of(2025, 1, 1, 10, 0));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        emailService.sendBooking(dto);

        verify(javaMailSender).send(any(MimeMessage.class));
    }



    @Test
    void sendCancel_validAppointment_sendsEmail() throws Exception {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        emailService.sendCancel(1L);

        verify(javaMailSender).send(any(MimeMessage.class));
    }




    @Test
    void sendConfirmation_valid_sendsEmail() throws Exception {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        emailService.sendConfirmation(1L);

        verify(javaMailSender).send(any(MimeMessage.class));
    }




}

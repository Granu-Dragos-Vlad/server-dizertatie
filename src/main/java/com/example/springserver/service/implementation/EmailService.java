package com.example.springserver.service.implementation;

import com.example.springserver.repository.AppointmentRepository;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.AppointmentDTO;
import com.example.springserver.repository.entity.User;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    public String sendVerificationCode(String to) {
        String verificationCode = generateVerificationCode();
        String emailContent = "Your verification code is: <b>" + verificationCode + "</b>. " +
                "It has an expiration time of 10 minutes";
        sendEmail(to, "Verification Code", emailContent);
        return verificationCode;
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom("patientapp00@gmail.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            javaMailSender.send(mimeMessage);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error sending email to " + to + ": " + e.getMessage(), e);
        }
    }

    public void sendBooking(AppointmentDTO appointment) {
        Optional<User> userOpt = userRepository.findById(appointment.getUserId());

        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with ID: " + appointment.getUserId());
        }

        User user = userOpt.get();
        String userEmail = user.getEmail();
        String formattedDate = appointment.getAppointmentDate().toString().replace("T", " ");

        String subject = "Appointment Confirmation";
        String body = "<h2>Appointment Confirmation</h2>"
                + "<p>Dear " + user.getUsername() + ",</p>"
                + "<p>Your appointment has been scheduled with <b>"
                + appointment.getDocname() + "</b> on <b>"
                + formattedDate + "</b>.</p>"
                + "<p>Thank you for using PatientApp!</p>";

        sendEmail(userEmail, subject, body);
    }

    public void sendCancel(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        User user = appointment.getUser();
        if (user == null || user.getEmail() == null) {
            throw new RuntimeException("User or user email not found for appointment ID: " + id);
        }

        String email = user.getEmail();
        String subject = "Appointment Cancellation Notice";
        String formattedDate = appointment.getAppointmentDate().toString().replace("T", " ");

        String body = "<h2>Appointment Cancelled</h2>"
                + "<p>Dear " + user.getUsername() + ",</p>"
                + "<p>Your appointment with <b>" + appointment.getDocname() + "</b> on <b>"
                + formattedDate + "</b> has been <b>cancelled</b>.</p>"
                + "<p>If this was a mistake, please book again from the PatientApp platform.</p>";

        sendEmail(email, subject, body);
    }

    public void sendConfirmation(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        User user = appointment.getUser();
        if (user == null || user.getEmail() == null) {
            throw new RuntimeException("User or user email not found for appointment ID: " + id);
        }

        String email = user.getEmail();
        String formattedDate = appointment.getAppointmentDate().toString().replace("T", " ");
        String doctor = appointment.getDocname() != null ? appointment.getDocname() : "the doctor";


        String subject = "Appointment Confirmation";
        String body = "<h2>Appointment Confirmed</h2>"
                + "<p>Dear " + user.getUsername() + ",</p>"
                + "<p>Your appointment with <b>" + doctor + "</b> on <b>"
                + formattedDate + "</b> has been <b>confirmed</b>.</p>"
                + "<p>Thank you for using PatientApp!</p>";
        sendEmail(email, subject, body);
    }




}

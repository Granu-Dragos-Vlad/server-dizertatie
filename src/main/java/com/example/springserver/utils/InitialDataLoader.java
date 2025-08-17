package com.example.springserver.utils;

import com.example.springserver.repository.entity.User;
import com.example.springserver.repository.entity.Medic;
import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.repository.entity.Appointment;
import com.example.springserver.repository.entity.Review;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.service.implementation.ClinicServiceImpl;
import com.example.springserver.repository.AppointmentRepository;
import com.example.springserver.service.implementation.AppointmentServiceImpl;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.service.implementation.UserServiceImpl;
import com.example.springserver.repository.ReviewRepository;
import com.example.springserver.service.implementation.ReviewServiceImpl;
import com.example.springserver.repository.MedicRepository;
import com.example.springserver.service.implementation.MedicServiceImpl;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InitialDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserServiceImpl userService;
    private final ClinicRepository clinicRepository;
    private final ClinicServiceImpl clinicService;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentServiceImpl appointmentService;
    private final ReviewRepository reviewRepository;
    private final ReviewServiceImpl reviewService;
    private final MedicRepository medicRepository;
    private final MedicServiceImpl medicService;

    public InitialDataLoader(UserRepository userRepository, UserServiceImpl userService, ClinicRepository clinicRepository, ClinicServiceImpl clinicService, AppointmentRepository appointmentRepository, AppointmentServiceImpl appointmentService, ReviewRepository reviewRepository, ReviewServiceImpl reviewService, MedicRepository medicRepository, MedicServiceImpl medicService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.clinicRepository = clinicRepository;
        this.clinicService = clinicService;
        this.appointmentRepository = appointmentRepository;
        this.appointmentService = appointmentService;
        this.reviewRepository = reviewRepository;
        this.reviewService = reviewService;
        this.medicRepository = medicRepository;
        this.medicService = medicService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User admin = new User("admin", "admin@example.com", "password1984");
            admin.setPassword(userService.hashPassword(admin.getPassword()));
            userRepository.save(admin);

            User user = new User("user", "user@example.com", "password123");
            user.setPassword(userService.hashPassword(user.getPassword()));
            userRepository.save(user);


            User user2 = new User("user2", "user2@example.com", "password445");
            user2.setPassword(userService.hashPassword(user2.getPassword()));
            userRepository.save(user2);

            User user3 = new User("user3", "user3@example.com", "password678");
            user3.setPassword(userService.hashPassword(user3.getPassword()));
            userRepository.save(user3);

            User user4 = new User("user4", "user4@example.com", "password789");
            user4.setPassword(userService.hashPassword(user4.getPassword()));
            userRepository.save(user4);

            Medic medic1 = new Medic("Dr. Popescu", "popescu@example.com", "pass123", "Cardiologie", "MB1001");
            medic1.setPassword(medicService.hashPassword(medic1.getPassword()));
            Clinic clinic1 = new Clinic("Clinic A", "Address A", "0729831083", medic1);
            medic1.setClinici(List.of(clinic1));

            Medic medic2 = new Medic("Dr. Ionescu", "ionescu@example.com", "pass234", "Dermatologie", "MB1002");
            medic2.setPassword(medicService.hashPassword(medic2.getPassword()));
            Clinic clinic2 = new Clinic("Clinic B", "Address B", "0756292690", medic2);
            medic2.setClinici(List.of(clinic2));

            Medic medic3 = new Medic("Dr. Georgescu", "georgescu@example.com", "pass345", "Pediatrie", "MB1003");
            medic3.setPassword(medicService.hashPassword(medic3.getPassword()));
            Clinic clinic3 = new Clinic("Clinic C", "Address C", "0730280624", medic3);
            medic3.setClinici(List.of(clinic3));

            Medic medic4 = new Medic("Dr. Radu", "radu@example.com", "pass456", "Neurologie", "MB1004");
            medic4.setPassword(medicService.hashPassword(medic4.getPassword()));
            Clinic clinic4 = new Clinic("Clinic D", "Address D", "0725364562", medic4);
            medic4.setClinici(List.of(clinic4));

            Medic medic5 = new Medic("Dr. Dima", "dima@example.com", "pass567", "Ortopedie", "MB1005");
            medic5.setPassword(medicService.hashPassword(medic5.getPassword()));
            Clinic clinic5 = new Clinic("Clinic E", "Address E", "0729187239", medic5);
            medic5.setClinici(List.of(clinic5));

            medicRepository.save(medic1);
            medicRepository.save(medic2);
            medicRepository.save(medic3);
            medicRepository.save(medic4);
            medicRepository.save(medic5);

            appointmentRepository.save(new Appointment(user, clinic1, LocalDateTime.parse("2025-04-01T10:00"),"Dr. Popescu"));
            appointmentRepository.save(new Appointment(user2, clinic2, LocalDateTime.parse("2025-04-02T11:00"),"Dr. Radu"));
            appointmentRepository.save(new Appointment(user3, clinic3, LocalDateTime.parse("2025-04-03T12:00"),"Dr. Dima"));
            appointmentRepository.save(new Appointment(user4, clinic4, LocalDateTime.parse("2025-04-04T13:00"),"Dr.Georgescu"));
            appointmentRepository.save(new Appointment(admin, clinic5, LocalDateTime.parse("2025-04-05T14:00"),"Dr. Ionescu"));

            reviewRepository.save(new Review(user, clinic1, 4.5, "Great service!"));
            reviewRepository.save(new Review(user2, clinic2, 3.0, "Good, but could improve."));
            reviewRepository.save(new Review(user3, clinic3, 5.0, "Excellent experience!"));
            reviewRepository.save(new Review(user4, clinic4, 4.0, "Very satisfied with the service."));
            reviewRepository.save(new Review(admin, clinic5, 2.5, "Not bad, but needs improvement."));
        }
    }
}

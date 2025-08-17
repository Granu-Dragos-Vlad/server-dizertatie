package com.example.springserver.service.implementation;

import com.example.springserver.repository.MedicRepository;
import com.example.springserver.repository.entity.Medic;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.MedicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

@Service
public class MedicServiceImpl implements MedicService {

    private final MedicRepository medicRepository;

    @Autowired
    public MedicServiceImpl(MedicRepository medicRepository) {
        this.medicRepository = medicRepository;
    }

    @Override
    public Boolean deleteMedic(Long id) {
        if (medicRepository.existsById(id)) {
            medicRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<Medic> getAllMedics() {
        return medicRepository.findAll();
    }

    @Override
    public Medic getMedicById(Long id) {
        Optional<Medic> optionalMedic = medicRepository.findById(id);
        return optionalMedic.orElse(null);
    }
    @Override
    public Medic saveMedic(Medic medic) {
        medic.setPassword(hashPassword(medic.getPassword()));
        return medicRepository.save(medic);
    }

    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashedBytes) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    @Override
    public boolean authenticate(String email, String password) {

        Optional<Medic> medicOptional = medicRepository.findByEmail(email);

        if (medicOptional.isPresent()) {
            Medic medic = medicOptional.get();


            return hashPassword(password).equals(medic.getPassword());
        }

        return false;
    }
}

package com.example.springserver.service;

import com.example.springserver.repository.entity.Medic;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface MedicService {

     Medic saveMedic(Medic medic);
     Boolean deleteMedic(Long id);
     List<Medic> getAllMedics();
     Medic getMedicById(Long id);
    boolean authenticate(String email, String password);
}

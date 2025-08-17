package com.example.springserver.service.implementation;

import com.example.springserver.exception.ClinicNotFoundException;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.service.ClinicService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClinicServiceImpl implements ClinicService {

    private final ClinicRepository clinicRepository;

    public ClinicServiceImpl(ClinicRepository clinicRepository) {
        this.clinicRepository = clinicRepository;
    }

    @Override
    public void addClinic(String name, String address, String phone) {
        Clinic clinic = new Clinic();
        clinic.setName(name);
        clinic.setAddress(address);
        clinic.setPhone(phone);
        clinicRepository.save(clinic);
    }

    @Override
    public Boolean deleteClinic(Long id) {
        Optional<Clinic> clinic = clinicRepository.findById(id);
        if (clinic.isPresent()) {
            clinicRepository.delete(clinic.get());
        } else {
            throw new ClinicNotFoundException("Clinic not found with id " + id);
        }
        return true;
    }

    @Override
    public List<Clinic> getAllClinics() {
        return clinicRepository.findAll();
    }

    @Override
    public Clinic getClinicById(Long id) {
        Optional<Clinic> clinic = clinicRepository.findById(id);
        if (clinic.isPresent()) {
            return clinic.get();
        } else {
            throw new ClinicNotFoundException("Clinic not found with id " + id);
        }
    }
}

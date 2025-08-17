package com.example.springserver.service;

import com.example.springserver.repository.entity.Clinic;
import java.util.List;

public interface ClinicService {

    void addClinic(String name, String address, String phone);

    Boolean deleteClinic(Long id);

    List<Clinic> getAllClinics();

    Clinic getClinicById(Long id);
}

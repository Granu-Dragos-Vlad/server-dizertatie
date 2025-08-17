package com.example.springserver.controller;

import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.service.ClinicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clinics")
public class ClinicController {

    private final ClinicService clinicService;


    public ClinicController(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    @PostMapping
    public ResponseEntity<String> addClinic(@RequestBody Clinic clinic) {
        try {
            String nume = clinic.getName();
            String adresa = clinic.getAddress();
            String nrtel = clinic.getPhone();
            clinicService.addClinic(nume,adresa,nrtel);
            return new ResponseEntity<>("Clinic added successfully", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to add clinic: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteClinic(@PathVariable Long id) {
        try {
            Boolean deleted = clinicService.deleteClinic(id);
            if (deleted) {
                return new ResponseEntity<>("Clinic deleted successfully", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Clinic not found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete clinic: " + e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping
    public ResponseEntity<List<Clinic>> getAllClinics() {
        List<Clinic> clinics = clinicService.getAllClinics();
        return new ResponseEntity<>(clinics, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Clinic> getClinicById(@PathVariable Long id) {
        try {
            Clinic clinic = clinicService.getClinicById(id);
            return new ResponseEntity<>(clinic, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
}

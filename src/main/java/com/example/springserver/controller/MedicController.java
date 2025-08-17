package com.example.springserver.controller;

import com.example.springserver.repository.entity.Medic;
import com.example.springserver.repository.entity.MedicDTO;
import com.example.springserver.service.MedicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/medics")
public class MedicController {

    private final MedicService medicService;

    @Autowired
    public MedicController(MedicService medicService) {
        this.medicService = medicService;
    }

    @GetMapping
    public ResponseEntity<List<MedicDTO>> getAllMedici() {
        List<MedicDTO> dtoList = medicService.getAllMedics().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicDTO> getMedicById(@PathVariable Long id) {
        Medic medic = medicService.getMedicById(id);
        if (medic != null) {
            return ResponseEntity.ok(convertToDto(medic));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedic(@PathVariable Long id) {
        boolean deleted = medicService.deleteMedic(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<MedicDTO> createMedic(@RequestBody Medic medic) {
        Medic saved = medicService.saveMedic(medic);
        return ResponseEntity.ok(convertToDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicDTO> updateMedic(@PathVariable Long id, @RequestBody Medic medicUpdate) {
        Medic existing = medicService.getMedicById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setNume(medicUpdate.getNume());
        existing.setEmail(medicUpdate.getEmail());
        existing.setPassword(medicUpdate.getPassword());
        existing.setSpecializare(medicUpdate.getSpecializare());
        existing.setCodParafa(medicUpdate.getCodParafa());
        Medic updated = medicService.saveMedic(existing);
        return ResponseEntity.ok(convertToDto(updated));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<String> authenticate(@RequestBody Medic medicLogin) {
        boolean valid = medicService.authenticate(medicLogin.getEmail(), medicLogin.getPassword());
        if (valid) {
            return ResponseEntity.ok("Autentificare reușită");
        } else {
            return ResponseEntity.status(401).body("Date de autentificare invalide");
        }
    }

    private MedicDTO convertToDto(Medic medic) {
        return new MedicDTO(
                medic.getId(),
                medic.getNume(),
                medic.getEmail(),
                medic.getSpecializare(),
                medic.getCodParafa()
        );
    }
}

package com.example.springserver;

import com.example.springserver.exception.ClinicNotFoundException;
import com.example.springserver.repository.ClinicRepository;
import com.example.springserver.repository.entity.Clinic;
import com.example.springserver.service.implementation.ClinicServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class ClinicServiceTest {

    @Mock
    private ClinicRepository clinicRepository;

    @InjectMocks
    private ClinicServiceImpl clinicService;

    private Clinic clinic;

    @BeforeEach
    void setup() {
        clinic = new Clinic();
        clinic.setId(1L);
        clinic.setName("Clinic One");
        clinic.setAddress("123 Main St");
        clinic.setPhone("0123456789");
    }

    @Test
    void addClinic_success() {
        clinicService.addClinic("Clinic One", "123 Main St", "0123456789");

        verify(clinicRepository).save(any(Clinic.class));
    }

    @Test
    void deleteClinic_exists_returnsTrue() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        boolean result = clinicService.deleteClinic(1L);

        assertTrue(result);
        verify(clinicRepository).delete(clinic);
    }

    @Test
    void deleteClinic_notFound_throwsException() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ClinicNotFoundException.class, () ->
                clinicService.deleteClinic(1L));
    }

    @Test
    void getAllClinics_returnsList() {
        when(clinicRepository.findAll()).thenReturn(List.of(clinic));

        List<Clinic> result = clinicService.getAllClinics();

        assertEquals(1, result.size());
        assertEquals("Clinic One", result.get(0).getName());
    }

    @Test
    void getClinicById_found_returnsClinic() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.of(clinic));

        Clinic result = clinicService.getClinicById(1L);

        assertNotNull(result);
        assertEquals("Clinic One", result.getName());
    }

    @Test
    void getClinicById_notFound_throwsException() {
        when(clinicRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ClinicNotFoundException.class, () ->
                clinicService.getClinicById(1L));
    }
}

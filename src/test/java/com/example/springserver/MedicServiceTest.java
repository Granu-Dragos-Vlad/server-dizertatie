package com.example.springserver;

import com.example.springserver.repository.MedicRepository;
import com.example.springserver.repository.entity.Medic;
import com.example.springserver.service.implementation.MedicServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class MedicServiceTest {

    @Mock
    private MedicRepository medicRepository;

    @InjectMocks
    private MedicServiceImpl medicService;

    private Medic medic;

    @BeforeEach
    void setup() {
        medic = new Medic();
        medic.setId(1L);
        medic.setEmail("medic@example.com");
        medic.setPassword("securePass123");
    }

    @Test
    void deleteMedic_exists_returnsTrue() {
        when(medicRepository.existsById(1L)).thenReturn(true);

        boolean result = medicService.deleteMedic(1L);

        assertTrue(result);
        verify(medicRepository).deleteById(1L);
    }

    @Test
    void deleteMedic_notExists_returnsFalse() {
        when(medicRepository.existsById(1L)).thenReturn(false);

        boolean result = medicService.deleteMedic(1L);

        assertFalse(result);
        verify(medicRepository, never()).deleteById(anyLong());
    }

    @Test
    void getAllMedics_returnsList() {
        List<Medic> medics = List.of(medic);
        when(medicRepository.findAll()).thenReturn(medics);

        List<Medic> result = medicService.getAllMedics();

        assertEquals(1, result.size());
        assertEquals("medic@example.com", result.get(0).getEmail());
    }

    @Test
    void getMedicById_found_returnsMedic() {
        when(medicRepository.findById(1L)).thenReturn(Optional.of(medic));

        Medic result = medicService.getMedicById(1L);

        assertNotNull(result);
        assertEquals("medic@example.com", result.getEmail());
    }

    @Test
    void getMedicById_notFound_returnsNull() {
        when(medicRepository.findById(1L)).thenReturn(Optional.empty());

        Medic result = medicService.getMedicById(1L);

        assertNull(result);
    }

    @Test
    void saveMedic_encryptsPasswordAndSaves() {
        medic.setPassword("plainPassword");

        when(medicRepository.save(any(Medic.class))).thenAnswer(invocation -> {
            Medic saved = invocation.getArgument(0);
            assertNotEquals("plainPassword", saved.getPassword());
            return saved;
        });

        Medic result = medicService.saveMedic(medic);

        assertNotNull(result.getPassword());
    }

    @Test
    void authenticate_success_returnsTrue() {
        String rawPassword = "test123";
        String hashedPassword = medicService.hashPassword(rawPassword);

        medic.setPassword(hashedPassword);

        when(medicRepository.findByEmail("medic@example.com")).thenReturn(Optional.of(medic));

        boolean result = medicService.authenticate("medic@example.com", rawPassword);

        assertTrue(result);
    }

    @Test
    void authenticate_wrongPassword_returnsFalse() {
        String correctPassword = "correctPass";
        String incorrectPassword = "wrongPass";
        medic.setPassword(medicService.hashPassword(correctPassword));

        when(medicRepository.findByEmail("medic@example.com")).thenReturn(Optional.of(medic));

        boolean result = medicService.authenticate("medic@example.com", incorrectPassword);

        assertFalse(result);
    }

    @Test
    void authenticate_userNotFound_returnsFalse() {
        when(medicRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        boolean result = medicService.authenticate("notfound@example.com", "any");

        assertFalse(result);
    }
}


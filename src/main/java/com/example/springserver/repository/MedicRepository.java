package com.example.springserver.repository;

import com.example.springserver.repository.entity.Medic;
import com.example.springserver.repository.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicRepository extends JpaRepository<Medic,Long> {

    Optional<Medic> findByNume(String nume);
    Optional<Medic> findByEmail(String email);
    void delete(Medic medic);
}


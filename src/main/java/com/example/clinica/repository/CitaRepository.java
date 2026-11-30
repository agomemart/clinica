package com.example.clinica.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clinica.model.Cita;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    
}

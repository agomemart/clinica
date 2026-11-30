package com.example.clinica.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clinica.model.Especialidad;

public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {
    
}

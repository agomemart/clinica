package com.example.clinica.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clinica.model.Mascota;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    
}

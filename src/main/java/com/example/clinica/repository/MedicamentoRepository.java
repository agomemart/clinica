package com.example.clinica.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clinica.model.Medicamento;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
    
}

package com.example.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clinica.model.Especie;
import com.example.clinica.model.Mascota;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    List<Mascota> findByPropietarioId(long propietarioId);
    List<Mascota> findByEspecie(Especie especie);
}

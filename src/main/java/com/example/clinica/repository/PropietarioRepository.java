package com.example.clinica.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.clinica.model.Propietario;

public interface PropietarioRepository extends JpaRepository<Propietario, Long> {
    Optional<Propietario> findByDni(String dni);

    List<Propietario> findByApellidosContainingIgnoreCase(String texto);

    @Query("SELECT DISTINCT p FROM Propietario p LEFT JOIN FETCH p.mascotas ORDER BY p.apellidos, p.nombre")
    List<Propietario> findAllConMascotas();
}

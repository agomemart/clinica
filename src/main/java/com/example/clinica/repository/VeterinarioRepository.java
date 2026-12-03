package com.example.clinica.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.clinica.model.Veterinario;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {

    Optional<Veterinario> findByNumColegiado(String numColegiado);

    // =====================================================================================
    // EJERCICIO 3 (JPQL)
    // Veterinarios que tienen una especialidad (se llama con "Cirugía").
    // JOIN sobre la relación @ManyToMany: v.especialidades.
    // =====================================================================================
    @Query("""
            SELECT DISTINCT v FROM Veterinario v
            JOIN v.especialidades e
            WHERE e.nombre = :especialidad
            ORDER BY v.apellidos, v.nombre
            """)
    List<Veterinario> findByEspecialidad(@Param("especialidad") String especialidad);
}

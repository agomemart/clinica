package com.example.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.clinica.model.Medicamento;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    List<Medicamento> findByNombreContainingIgnoreCase(String texto);

    // =====================================================================================
    // EJERCICIO 4 (JPQL)
    // Medicamentos recetados a una mascota a lo largo de toda su historia.
    // Recorre las relaciones: Cita -> Tratamiento -> Medicamento. DISTINCT evita repetidos.
    // =====================================================================================
    @Query("""
            SELECT DISTINCT m FROM Cita c
            JOIN c.tratamientos t
            JOIN t.medicamento m
            WHERE c.mascota.id = :mascotaId
            ORDER BY m.nombre
            """)
    List<Medicamento> findRecetadosAMascota(@Param("mascotaId") long mascotaId);
}

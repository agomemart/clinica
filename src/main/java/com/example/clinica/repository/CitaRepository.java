package com.example.clinica.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.clinica.dto.IngresosPorVeterinarioDTO;
import com.example.clinica.model.Cita;
import com.example.clinica.model.EstadoCita;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByEstado(EstadoCita estado);

    // =====================================================================================
    // EJERCICIO 2 (JPQL con JOIN FETCH)
    // Citas de un día con su mascota, el propietario de la mascota y el veterinario
    // en UNA SOLA SELECT. Sin JOIN FETCH habría una consulta extra por cada cita (carga perezosa).
    // =====================================================================================
    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.mascota m
            JOIN FETCH m.propietario
            JOIN FETCH c.veterinario
            WHERE c.fechaHora >= :inicio AND c.fechaHora < :fin
            ORDER BY c.fechaHora
            """)
    List<Cita> findCitasDelDia(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // =====================================================================================
    // EJERCICIO 5 (validación: un veterinario no puede tener dos citas PROGRAMADA a la misma hora)
    // Cuenta las citas de ese veterinario a esa hora con ese estado. Si el resultado es mayor que 0,
    // la cita nueva se rechaza (la comprobación se hace en registrarCita del menú).
    // =====================================================================================
    @Query("""
            SELECT COUNT(c) FROM Cita c
            WHERE c.veterinario.id = :veterinarioId
              AND c.fechaHora = :fechaHora
              AND c.estado = :estado
            """)
    long contarCitasDelVeterinario(@Param("veterinarioId") long veterinarioId,
            @Param("fechaHora") LocalDateTime fechaHora, @Param("estado") EstadoCita estado);

    // =====================================================================================
    // EJERCICIO 6 (JPQL)
    // Facturación total de cada veterinario en un mes, contando solo las citas del estado indicado
    // (se llama con REALIZADA). Agrupa por veterinario con GROUP BY y devuelve un DTO por fila.
    // El mes se pasa como rango: desde el día 1 (incluido) hasta el día 1 del mes siguiente (excluido).
    // =====================================================================================
    @Query("""
            SELECT NEW com.example.clinica.dto.IngresosPorVeterinarioDTO(
                       v.nombre, v.apellidos, COUNT(c), SUM(c.precio))
            FROM Cita c JOIN c.veterinario v
            WHERE c.estado = :estado AND c.fechaHora >= :desde AND c.fechaHora < :hasta
            GROUP BY v.id, v.nombre, v.apellidos
            ORDER BY v.apellidos
            """)
    List<IngresosPorVeterinarioDTO> facturacionPorVeterinario(@Param("estado") EstadoCita estado,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    // =====================================================================================
    // EXTRA (ejemplo de JOIN FETCH): citas de una mascota con veterinario, tratamientos y medicamentos.
    // =====================================================================================
    @Query("""
            SELECT DISTINCT c FROM Cita c
            JOIN FETCH c.veterinario
            LEFT JOIN FETCH c.tratamientos t
            LEFT JOIN FETCH t.medicamento
            WHERE c.mascota.id = :mascotaId
            ORDER BY c.fechaHora DESC
            """)
    List<Cita> findDetalleByMascotaId(@Param("mascotaId") long mascotaId);
}

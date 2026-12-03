package com.example.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.clinica.model.Especie;
import com.example.clinica.model.Mascota;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    List<Mascota> findByPropietarioId(long propietarioId);

    List<Mascota> findByEspecie(Especie especie);

    @Query("SELECT m FROM Mascota m WHERE LOWER(m.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) ORDER BY m.nombre")
    List<Mascota> buscarPorNombre(@Param("texto") String texto);
}

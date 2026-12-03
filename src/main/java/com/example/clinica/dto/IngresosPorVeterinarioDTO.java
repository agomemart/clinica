package com.example.clinica.dto;

import java.math.BigDecimal;

// DTO (record) para el resultado del ejercicio 6. COUNT devuelve Long y SUM de BigDecimal devuelve BigDecimal.
public record IngresosPorVeterinarioDTO(String nombre, String apellidos, Long numCitas, BigDecimal total) {
}

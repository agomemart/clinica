package com.example.clinica.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "citas")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false)
    private LocalDateTime fechaHora;
    private String motivo;
    // ENUM guardado como texto: "PROGRAMADA", "REALIZADA"... (ver explicación en Mascota.especie)
    @Enumerated(EnumType.STRING)
    private EstadoCita estado;
    @Column(length = 1000)
    private String diagnostico;
    @Column(precision = 10, scale = 2)
    private BigDecimal precio;
    // ===== CARGA PEREZOSA (LAZY) =====
    // Al leer una cita, JPA NO consulta la mascota ni el veterinario: pone un "proxy" vacío.
    // Los datos se piden a la BD solo cuando se usan, y solo si la sesión sigue abierta.
    // Si se usan después (sesión cerrada) salta LazyInitializationException.
    // La solución es traerlos en la misma consulta con JOIN FETCH (ver CitaRepository).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veterinario_id", nullable = false)
    private Veterinario veterinario;
    // @OneToMany(cascade = ALL, orphanRemoval = true) =====
    // cascade = ALL: las operaciones sobre la cita (guardar, borrar...) se propagan a sus tratamientos.
    //                Con guardar la cita se guardan sus tratamientos, sin llamar a un repositorio de Tratamiento.
    // orphanRemoval = true: si quitamos un tratamiento de la lista, se BORRA de la BD (queda "huérfano").
    // Tiene sentido porque un tratamiento no existe sin su cita (composición).
    @OneToMany(mappedBy = "cita", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tratamiento> tratamientos = new ArrayList<>();

    public Cita(LocalDateTime fechaHora, String motivo, EstadoCita estado, String diagnostico, BigDecimal precio) {
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.estado = estado;
        this.diagnostico = diagnostico;
        this.precio = precio;
    }

    public Cita() {
    }

    public void addTratamiento(Tratamiento tratamiento) {
        tratamientos.add(tratamiento);
        tratamiento.setCita(this);
    }

    public void removeTratamiento(Tratamiento tratamiento) {
        tratamientos.remove(tratamiento);
        tratamiento.setCita(null);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

    public List<Tratamiento> getTratamientos() {
        return tratamientos;
    }

    public void setTratamientos(List<Tratamiento> tratamientos) {
        this.tratamientos = tratamientos;
    }

    @Override
    public String toString() {
        return "Cita [id=" + id + ", fechaHora=" + fechaHora + ", motivo=" + motivo + ", estado=" + estado
                + ", diagnostico=" + diagnostico + ", precio=" + precio + "]";
    }
}
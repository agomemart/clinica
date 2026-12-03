package com.example.clinica.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "historiales")
public class HistorialClinico {
    // El id NO se genera: es el mismo número que el id de su mascota (clave primaria compartida)
    @Id
    private long id;
    private LocalDate fechaApertura;
    private String alergias;
    @Column(length = 1000)
    private String observaciones;
    // ===== @MapsId =====
    // @MapsId copia el id de la mascota en el @Id de este historial.
    // Resultado: la tabla "historiales" tiene UNA sola columna (mascota_id) que es a la vez PK y FK,
    // y por eso una mascota solo puede tener un historial.
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    public HistorialClinico(LocalDate fechaApertura, String alergias, String observaciones) {
        this.fechaApertura = fechaApertura;
        this.alergias = alergias;
        this.observaciones = observaciones;
    }

    public HistorialClinico() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDate fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    @Override
    public String toString() {
        return "HistorialClinico [id=" + id + ", fechaApertura=" + fechaApertura + ", alergias=" + alergias
                + ", observaciones=" + observaciones + "]";
    }
}
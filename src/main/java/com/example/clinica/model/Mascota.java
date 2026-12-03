package com.example.clinica.model;

import java.time.LocalDate;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mascotas")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false)
    private String nombre;
    // ===== ENUM =====
    // Sin @Enumerated se guardaría el número de posición (0, 1, 2...) y cambiar el orden del enum
    // estropearía los datos. Con EnumType.STRING se guarda el texto: "PERRO", "GATO"...
    @Enumerated(EnumType.STRING)
    private Especie especie;
    private String raza;
    private LocalDate fechaNacimiento;
    @Column(unique = true)
    private String numeroChip;
    private double peso;
    // LAZY: al cargar la mascota NO se carga el propietario hasta que se use (ver demo de carga perezosa)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propietario_id", nullable = false)
    private Propietario propietario;
    // Lado inverso: la clave foránea está en Cita.mascota, por eso lleva mappedBy
    @OneToMany(mappedBy = "mascota")
    private List<Cita> citas = new ArrayList<>();
    // Lado inverso del 1:1: el lado propietario (con @MapsId) es HistorialClinico.mascota.
    // cascade = ALL: al guardar la mascota se guarda también su historial.
    @OneToOne(mappedBy = "mascota", cascade = CascadeType.ALL, orphanRemoval = true)
    private HistorialClinico historial;

    public Mascota(String nombre, Especie especie, String raza, LocalDate fechaNacimiento, String numeroChip,
            double peso) {
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.fechaNacimiento = fechaNacimiento;
        this.numeroChip = numeroChip;
        this.peso = peso;
    }

    public Mascota() {
    }

    public void setHistorial(HistorialClinico historial) {
        this.historial = historial;
        if (historial != null) {
            historial.setMascota(this);
        }
    }

    public HistorialClinico getHistorial() {
        return historial;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNumeroChip() {
        return numeroChip;
    }

    public void setNumeroChip(String numeroChip) {
        this.numeroChip = numeroChip;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public List<Cita> getCitas() {
        return citas;
    }

    public void setCitas(List<Cita> citas) {
        this.citas = citas;
    }

    @Override
    public String toString() {
        return "Mascota [id=" + id + ", nombre=" + nombre + ", especie=" + especie + ", raza=" + raza
                + ", fechaNacimiento=" + fechaNacimiento + ", numeroChip=" + numeroChip + ", peso=" + peso + "]";
    }
}
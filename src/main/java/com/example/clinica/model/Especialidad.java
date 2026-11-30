package com.example.clinica.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "especialidades")
public class Especialidad {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long id;
    private String nombre;
    
    public Especialidad(String nombre) {
        this.nombre = nombre;
    }

    public Especialidad() {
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

    @Override
    public String toString() {
        return "Especialidad [id=" + id + ", nombre=" + nombre + "]";
    }

    
}

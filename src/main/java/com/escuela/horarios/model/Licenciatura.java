package com.escuela.horarios.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Una licenciatura/carrera (ej. "Ingeniería en Sistemas").
 * Agrupa a las materias que le pertenecen.
 */
@Entity
@Table(name = "licenciatura")
public class Licenciatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String nombre;

    @OneToMany(mappedBy = "licenciatura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Materia> materias = new ArrayList<>();

    public Licenciatura() {
    }

    public Licenciatura(String nombre) {
        this.nombre = nombre;
    }

    // Helper para mantener ambos lados de la relación sincronizados
    public void addMateria(Materia materia) {
        materias.add(materia);
        materia.setLicenciatura(this);
    }

    public void removeMateria(Materia materia) {
        materias.remove(materia);
        materia.setLicenciatura(null);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Materia> getMaterias() {
        return materias;
    }

    public void setMaterias(List<Materia> materias) {
        this.materias = materias;
    }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Licenciatura)) return false;
        Licenciatura that = (Licenciatura) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass());
    }
}

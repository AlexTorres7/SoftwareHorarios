package com.escuela.horarios.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Un maestro/docente. Contiene sus datos de contrato y sus bloques de
 * disponibilidad horaria. La relación con las materias que puede impartir
 * se modela aparte (ver {@link MaestroMateria}).
 */
@Entity
@Table(name = "maestro")
public class Maestro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(name = "horas_contrato", nullable = false)
    private int horasContrato;

    /** Capturado manualmente (según alcance acordado con el cliente). */
    @Column(name = "horas_asignadas", nullable = false)
    private int horasAsignadas;

    @OneToMany(mappedBy = "maestro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DisponibilidadSlot> disponibilidad = new ArrayList<>();

    public Maestro() {
    }

    public Maestro(String nombre, int horasContrato, int horasAsignadas) {
        this.nombre = nombre;
        this.horasContrato = horasContrato;
        this.horasAsignadas = horasAsignadas;
    }

    // Helpers para mantener sincronizada la relación bidireccional
    public void addDisponibilidad(DisponibilidadSlot slot) {
        disponibilidad.add(slot);
        slot.setMaestro(this);
    }

    public void removeDisponibilidad(DisponibilidadSlot slot) {
        disponibilidad.remove(slot);
        slot.setMaestro(null);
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

    public int getHorasContrato() {
        return horasContrato;
    }

    public void setHorasContrato(int horasContrato) {
        this.horasContrato = horasContrato;
    }

    public int getHorasAsignadas() {
        return horasAsignadas;
    }

    public void setHorasAsignadas(int horasAsignadas) {
        this.horasAsignadas = horasAsignadas;
    }

    public List<DisponibilidadSlot> getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(List<DisponibilidadSlot> disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Maestro)) return false;
        Maestro that = (Maestro) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass());
    }
}

package com.escuela.horarios.model;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Relación "este maestro puede impartir esta materia" (Sección 2 de la app).
 *
 * Se modela como entidad explícita (no un @ManyToMany simple) para poder
 * añadirle atributos más adelante sin migraciones dolorosas — por ejemplo,
 * cuando el motor de asignación calcule horas por materia.
 */
@Entity
@Table(
    name = "maestro_materia",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_maestro_materia",
        columnNames = {"maestro_id", "materia_id"}
    )
)
public class MaestroMateria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "maestro_id", nullable = false)
    private Maestro maestro;

    @ManyToOne(optional = false)
    @JoinColumn(name = "materia_id", nullable = false)
    private Materia materia;

    public MaestroMateria() {
    }

    public MaestroMateria(Maestro maestro, Materia materia) {
        this.maestro = maestro;
        this.materia = materia;
    }

    public Long getId() {
        return id;
    }

    public Maestro getMaestro() {
        return maestro;
    }

    public void setMaestro(Maestro maestro) {
        this.maestro = maestro;
    }

    public Materia getMateria() {
        return materia;
    }

    public void setMateria(Materia materia) {
        this.materia = materia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MaestroMateria)) return false;
        MaestroMateria that = (MaestroMateria) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass());
    }
}

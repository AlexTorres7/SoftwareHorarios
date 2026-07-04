package com.escuela.horarios.repository;

import com.escuela.horarios.model.Maestro;
import com.escuela.horarios.model.Materia;
import com.escuela.horarios.model.MaestroMateria;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Maneja la relación "este maestro puede impartir esta materia" (Sección 2).
 */
public class MaestroMateriaRepository {

    /** Materias que el maestro ya tiene asignadas. */
    public List<Materia> findMateriasAsignadas(Long maestroId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT mm.materia FROM MaestroMateria mm WHERE mm.maestro.id = :maestroId ORDER BY mm.materia.nombre",
                    Materia.class)
                    .setParameter("maestroId", maestroId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reemplaza el conjunto completo de materias asignadas a un maestro por
     * el conjunto recibido: agrega las relaciones nuevas y elimina las que
     * ya no aplican. Todo en una sola transacción.
     */
    public void sync(Long maestroId, List<Materia> materiasAsignadas) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Maestro maestro = em.find(Maestro.class, maestroId);

            List<MaestroMateria> existentes = em.createQuery(
                    "SELECT mm FROM MaestroMateria mm WHERE mm.maestro.id = :maestroId",
                    MaestroMateria.class)
                    .setParameter("maestroId", maestroId)
                    .getResultList();

            Set<Long> idsDeseados = materiasAsignadas.stream()
                    .map(Materia::getId)
                    .collect(Collectors.toSet());

            // Eliminar relaciones que ya no están en el conjunto deseado
            for (MaestroMateria mm : existentes) {
                if (!idsDeseados.contains(mm.getMateria().getId())) {
                    em.remove(mm);
                }
            }

            // Agregar relaciones nuevas que no existían antes
            Set<Long> idsExistentes = existentes.stream()
                    .map(mm -> mm.getMateria().getId())
                    .collect(Collectors.toSet());

            for (Materia materia : materiasAsignadas) {
                if (!idsExistentes.contains(materia.getId())) {
                    Materia materiaRef = em.getReference(Materia.class, materia.getId());
                    em.persist(new MaestroMateria(maestro, materiaRef));
                }
            }

            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}

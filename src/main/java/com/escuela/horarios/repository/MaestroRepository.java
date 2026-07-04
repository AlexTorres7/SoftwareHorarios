package com.escuela.horarios.repository;

import com.escuela.horarios.model.Maestro;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class MaestroRepository {

    public List<Maestro> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // fetch join para traer la disponibilidad en la misma consulta
            // (evita N+1 y problemas de lazy-loading al cerrar el EntityManager)
            return em.createQuery(
                    "SELECT DISTINCT m FROM Maestro m LEFT JOIN FETCH m.disponibilidad ORDER BY m.nombre",
                    Maestro.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Maestro findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Maestro.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Guarda un maestro nuevo o existente, incluyendo su lista de disponibilidad.
     * Como DisponibilidadSlot tiene cascade=ALL + orphanRemoval=true, basta con
     * persistir/mergear el Maestro: Hibernate agrega los slots nuevos y borra
     * los que se hayan quitado de la lista.
     */
    public void save(Maestro maestro) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (maestro.getId() == null) {
                em.persist(maestro);
            } else {
                em.merge(maestro);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Maestro maestro = em.find(Maestro.class, id);
            if (maestro != null) {
                em.remove(maestro);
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

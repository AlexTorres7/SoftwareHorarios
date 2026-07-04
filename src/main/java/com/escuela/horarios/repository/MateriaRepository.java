package com.escuela.horarios.repository;

import com.escuela.horarios.model.Materia;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class MateriaRepository {

    public List<Materia> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Materia m ORDER BY m.licenciatura.nombre, m.nombre",
                    Materia.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Materia findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Materia.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Materia materia) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (materia.getId() == null) {
                em.persist(materia);
            } else {
                em.merge(materia);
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
            Materia mat = em.find(Materia.class, id);
            if (mat != null) {
                em.remove(mat);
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

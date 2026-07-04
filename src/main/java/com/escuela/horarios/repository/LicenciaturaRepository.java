package com.escuela.horarios.repository;

import com.escuela.horarios.model.Licenciatura;
import com.escuela.horarios.persistence.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class LicenciaturaRepository {

    public List<Licenciatura> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT l FROM Licenciatura l ORDER BY l.nombre", Licenciatura.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Licenciatura findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Licenciatura.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Licenciatura licenciatura) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (licenciatura.getId() == null) {
                em.persist(licenciatura);
            } else {
                em.merge(licenciatura);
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
            Licenciatura lic = em.find(Licenciatura.class, id);
            if (lic != null) {
                em.remove(lic);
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

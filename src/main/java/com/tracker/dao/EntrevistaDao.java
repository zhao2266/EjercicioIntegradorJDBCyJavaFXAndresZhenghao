package com.tracker.dao;

import com.tracker.model.Entrevista;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class EntrevistaDao {

    public List<Entrevista> listarPorOferta(int idOferta) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT e FROM Entrevista e WHERE e.oferta.id = :idOferta ORDER BY e.fecha DESC, e.id DESC",
                            Entrevista.class)
                    .setParameter("idOferta", idOferta)
                    .getResultList();
        }
    }

    public Entrevista guardar(Entrevista entrevista) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Entrevista gestionada;
            if (entrevista.getId() == 0) {
                em.persist(entrevista);
                gestionada = entrevista;
            } else {
                gestionada = em.merge(entrevista);
            }
            tx.commit();
            return gestionada;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void borrar(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Entrevista entrevista = em.find(Entrevista.class, id);
            if (entrevista != null) {
                em.remove(entrevista);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
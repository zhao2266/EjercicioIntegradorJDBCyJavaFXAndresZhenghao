package com.tracker.dao;

import com.tracker.model.Nota;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class NotaDao {

    public List<Nota> listarPorOferta(int idOferta) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT n FROM Nota n WHERE n.oferta.id = :idOferta ORDER BY n.fecha DESC, n.id DESC",
                            Nota.class)
                    .setParameter("idOferta", idOferta)
                    .getResultList();
        }
    }

    public Nota guardar(Nota nota) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Nota gestionada;
            if (nota.getId() == 0) {
                em.persist(nota);
                gestionada = nota;
            } else {
                gestionada = em.merge(nota);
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
            Nota nota = em.find(Nota.class, id);
            if (nota != null) {
                em.remove(nota);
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
package com.tracker.dao;

import com.tracker.model.Contacto;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ContactoDao {

    public List<Contacto> listar() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Contacto c JOIN FETCH c.empresaActual ORDER BY c.nombre ASC",
                            Contacto.class)
                    .getResultList();
        }
    }

    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Contacto c JOIN FETCH c.empresaActual e WHERE e.id = :idEmpresa ORDER BY c.nombre ASC",
                            Contacto.class)
                    .setParameter("idEmpresa", idEmpresa)
                    .getResultList();
        }
    }

    public Contacto guardar(Contacto contacto) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Contacto gestionado;
            if (contacto.getId() == 0) {
                em.persist(contacto);
                gestionado = contacto;
            } else {
                gestionado = em.merge(contacto);
            }
            tx.commit();
            return gestionado;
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
            Contacto contacto = em.find(Contacto.class, id);
            if (contacto != null) {
                em.remove(contacto);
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
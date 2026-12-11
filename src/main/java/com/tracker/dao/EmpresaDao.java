package com.tracker.dao;

import com.tracker.model.Empresa;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class EmpresaDao {

    public List<Empresa> listar() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            TypedQuery<Empresa> query = em.createQuery(
                    "SELECT e FROM Empresa e ORDER BY e.nombre ASC", Empresa.class);
            return query.getResultList();
        }
    }

    public Empresa buscarPorId(int id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.find(Empresa.class, id);
        }
    }

    public Empresa buscarPorNombre(EntityManager em, String nombre) {
        List<Empresa> resultados = em.createQuery(
                        "SELECT e FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)", Empresa.class)
                .setParameter("nombre", nombre.trim())
                .setMaxResults(1)
                .getResultList();
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public Empresa guardar(Empresa empresa) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa gestionada = empresa.getId() == 0 ? persistir(em, empresa) : em.merge(empresa);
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

    private Empresa persistir(EntityManager em, Empresa empresa) {
        em.persist(empresa);
        return empresa;
    }

    public void borrar(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa empresa = em.find(Empresa.class, id);
            if (empresa != null) {
                em.remove(empresa);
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
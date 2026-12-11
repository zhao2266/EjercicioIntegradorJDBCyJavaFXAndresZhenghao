package com.tracker.dao;

import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OfertaDao {

    public List<Oferta> listar(FiltroOferta filtro) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Oferta o JOIN FETCH o.empresa e WHERE 1 = 1");
            Map<String, Object> parametros = new HashMap<>();

            if (filtro != null) {
                if (filtro.empresa() != null) {
                    jpql.append(" AND e.id = :empresaId");
                    parametros.put("empresaId", filtro.empresa().getId());
                }
                if (filtro.estado() != null && !filtro.estado().isBlank()) {
                    jpql.append(" AND o.estado = :estado");
                    parametros.put("estado", filtro.estado());
                }
                if (filtro.salarioMinimo() > 0) {
                    jpql.append(" AND o.salario >= :salarioMinimo");
                    parametros.put("salarioMinimo", filtro.salarioMinimo());
                }
                if (filtro.fechaDesde() != null) {
                    jpql.append(" AND o.fechaPostulacion >= :fechaDesde");
                    parametros.put("fechaDesde", filtro.fechaDesde());
                }
                if (filtro.titulo() != null && !filtro.titulo().isBlank()) {
                    jpql.append(" AND LOWER(o.titulo) LIKE LOWER(:titulo)");
                    parametros.put("titulo", "%" + filtro.titulo().trim() + "%");
                }
            }

            jpql.append(" ORDER BY o.fechaPostulacion DESC, o.id DESC");
            TypedQuery<Oferta> query = em.createQuery(jpql.toString(), Oferta.class);
            for (Map.Entry<String, Object> entry : parametros.entrySet()) {
                query.setParameter(entry.getKey(), entry.getValue());
            }
            return query.getResultList();
        }
    }

    public Oferta buscarConRelaciones(int id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<Oferta> lista = em.createQuery(
                            "SELECT DISTINCT o FROM Oferta o " +
                                    "JOIN FETCH o.empresa " +
                                    "LEFT JOIN FETCH o.entrevistas " +
                                    "LEFT JOIN FETCH o.notas " +
                                    "WHERE o.id = :id", Oferta.class)
                    .setParameter("id", id)
                    .getResultList();
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public Oferta guardar(Oferta oferta) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Oferta gestionada = oferta.getId() == 0 ? persistir(em, oferta) : em.merge(oferta);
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

    private Oferta persistir(EntityManager em, Oferta oferta) {
        em.persist(oferta);
        return oferta;
    }

    public void cambiarEstado(int id, String nuevoEstado) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta != null) {
                oferta.setEstado(nuevoEstado);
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

    public void borrar(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta != null) {
                em.remove(oferta);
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
package com.tracker.dao;

import com.tracker.model.EstadisticaEmpresa;
import com.tracker.model.EstadisticaEstado;
import com.tracker.model.EstadisticaMes;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EstadisticasDao {

    public List<EstadisticaEmpresa> ofertasPorEmpresa() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<Object[]> filas = em.createQuery(
                            "SELECT o.empresa.nombre, COUNT(o) FROM Oferta o " +
                                    "GROUP BY o.empresa.nombre ORDER BY COUNT(o) DESC, o.empresa.nombre ASC",
                            Object[].class)
                    .getResultList();
            List<EstadisticaEmpresa> resultado = new ArrayList<>();
            for (Object[] fila : filas) {
                resultado.add(new EstadisticaEmpresa((String) fila[0], (Long) fila[1]));
            }
            return resultado;
        }
    }

    public List<EstadisticaEstado> estadisticasPorEstado() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            Long totalLong = em.createQuery("SELECT COUNT(o) FROM Oferta o", Long.class)
                    .getSingleResult();
            long total = totalLong != null ? totalLong : 0L;

            List<Object[]> filas = em.createQuery(
                            "SELECT o.estado, COUNT(o) FROM Oferta o GROUP BY o.estado ORDER BY o.estado ASC",
                            Object[].class)
                    .getResultList();

            List<EstadisticaEstado> resultado = new ArrayList<>();
            for (Object[] fila : filas) {
                String estado = (String) fila[0];
                long cantidad = (Long) fila[1];
                double porcentaje = total > 0 ? (cantidad * 100.0) / total : 0.0;
                resultado.add(new EstadisticaEstado(estado, cantidad, porcentaje));
            }
            return resultado;
        }
    }

    public double porcentajeExitoAceptadas() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            Long totalLong = em.createQuery("SELECT COUNT(o) FROM Oferta o", Long.class)
                    .getSingleResult();
            long total = totalLong != null ? totalLong : 0L;
            if (total == 0) {
                return 0.0;
            }
            Long aceptadasLong = em.createQuery(
                            "SELECT COUNT(o) FROM Oferta o WHERE o.estado = :estado", Long.class)
                    .setParameter("estado", "aceptado")
                    .getSingleResult();
            long aceptadas = aceptadasLong != null ? aceptadasLong : 0L;
            return (aceptadas * 100.0) / total;
        }
    }

    public List<EstadisticaMes> ofertasPorMes() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<LocalDate> fechas = em.createQuery(
                            "SELECT o.fechaPostulacion FROM Oferta o ORDER BY o.fechaPostulacion ASC",
                            LocalDate.class)
                    .getResultList();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            Map<String, Long> conteoPorMes = new LinkedHashMap<>();
            for (LocalDate fecha : fechas) {
                if (fecha != null) {
                    String clave = fecha.format(formatter);
                    conteoPorMes.put(clave, conteoPorMes.getOrDefault(clave, 0L) + 1L);
                }
            }
            List<EstadisticaMes> resultado = new ArrayList<>();
            for (Map.Entry<String, Long> entry : conteoPorMes.entrySet()) {
                resultado.add(new EstadisticaMes(entry.getKey(), entry.getValue()));
            }
            return resultado;
        }
    }
}
package com.tracker.service;

import com.tracker.dao.EmpresaDao;
import com.tracker.dao.OfertaDao;
import com.tracker.model.Empresa;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;
import com.tracker.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OfertaService {

    private static final DateTimeFormatter FORMATO_CSV = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OfertaDao ofertaDao = new OfertaDao();
    private final EmpresaDao empresaDao = new EmpresaDao();

    public List<Oferta> listar(FiltroOferta filtro) {
        return ofertaDao.listar(filtro);
    }

    public Oferta buscarConRelaciones(int id) {
        return ofertaDao.buscarConRelaciones(id);
    }

    public Oferta guardar(Oferta oferta) {
        if (oferta == null) {
            throw new IllegalArgumentException("La oferta no puede ser nula");
        }
        if (oferta.getTitulo() == null || oferta.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        if (oferta.getEmpresa() == null) {
            throw new IllegalArgumentException("Selecciona una empresa");
        }
        if (oferta.getEstado() == null || oferta.getEstado().isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        if (oferta.getFechaPostulacion() == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria");
        }
        if (oferta.getSalario() < 0) {
            throw new IllegalArgumentException("El salario no puede ser negativo");
        }
        oferta.setTitulo(oferta.getTitulo().trim());
        return ofertaDao.guardar(oferta);
    }

    public void cambiarEstado(int id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }
        ofertaDao.cambiarEstado(id, nuevoEstado);
    }

    public void borrar(int id) {
        ofertaDao.borrar(id);
    }

    public int importarCsv(Path ruta) throws IOException {
        List<String> lineas = Files.readAllLines(ruta);
        int importadas = 0;
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea == null || linea.isBlank()) {
                    continue;
                }
                String[] campos = linea.split(";", -1);
                if (campos.length < 7) {
                    throw new IllegalArgumentException("Línea con formato incorrecto en CSV: " + linea);
                }
                String nombreEmpresa = campos[2].trim();
                Empresa empresa = empresaDao.buscarPorNombre(em, nombreEmpresa);
                if (empresa == null) {
                    empresa = new Empresa(nombreEmpresa, "Sin especificar", "", LocalDate.now());
                    em.persist(empresa);
                }
                String estadoNormalizado = normalizarEstado(campos[3].trim());
                LocalDate fecha = LocalDate.parse(campos[4].trim(), FORMATO_CSV);
                Oferta oferta = new Oferta(
                        empresa,
                        campos[1].trim(),
                        "",
                        estadoNormalizado,
                        fecha,
                        campos[5].trim(),
                        0.0
                );
                String textoNota = campos[6].trim();
                if (!textoNota.isEmpty()) {
                    oferta.agregarNota(new Nota(oferta, textoNota, LocalDate.now()));
                }
                em.persist(oferta);
                importadas++;
            }
            tx.commit();
            return importadas;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private String normalizarEstado(String estado) {
        if ("rechazada".equalsIgnoreCase(estado)) {
            return "rechazado";
        }
        if ("aceptada".equalsIgnoreCase(estado)) {
            return "aceptado";
        }
        return estado.toLowerCase();
    }
}
package com.tracker.service;

import com.tracker.dao.EntrevistaDao;
import com.tracker.model.Entrevista;
import java.util.List;

public class EntrevistaService {

    private final EntrevistaDao entrevistaDao = new EntrevistaDao();

    public List<Entrevista> listarPorOferta(int idOferta) {
        return entrevistaDao.listarPorOferta(idOferta);
    }

    public Entrevista guardar(Entrevista entrevista) {
        if (entrevista == null) {
            throw new IllegalArgumentException("La entrevista no puede ser nula");
        }
        if (entrevista.getOferta() == null) {
            throw new IllegalArgumentException("La entrevista debe estar asociada a una oferta");
        }
        if (entrevista.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la entrevista es obligatoria");
        }
        if (entrevista.getTipo() == null || entrevista.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo de entrevista es obligatorio");
        }
        if (entrevista.getResultado() == null || entrevista.getResultado().isBlank()) {
            throw new IllegalArgumentException("El resultado de la entrevista es obligatorio");
        }
        return entrevistaDao.guardar(entrevista);
    }

    public void borrar(int id) {
        entrevistaDao.borrar(id);
    }
}
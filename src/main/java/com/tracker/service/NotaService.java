package com.tracker.service;

import com.tracker.dao.NotaDao;
import com.tracker.model.Nota;
import java.time.LocalDate;
import java.util.List;

public class NotaService {

    private final NotaDao notaDao = new NotaDao();

    public List<Nota> listarPorOferta(int idOferta) {
        return notaDao.listarPorOferta(idOferta);
    }

    public Nota guardar(Nota nota) {
        if (nota == null) {
            throw new IllegalArgumentException("La nota no puede ser nula");
        }
        if (nota.getOferta() == null) {
            throw new IllegalArgumentException("La nota debe pertenecer a una oferta");
        }
        if (nota.getContenido() == null || nota.getContenido().isBlank()) {
            throw new IllegalArgumentException("El contenido de la nota no puede estar vacío");
        }
        if (nota.getFecha() == null) {
            nota.setFecha(LocalDate.now());
        }
        nota.setContenido(nota.getContenido().trim());
        return notaDao.guardar(nota);
    }

    public void borrar(int id) {
        notaDao.borrar(id);
    }
}
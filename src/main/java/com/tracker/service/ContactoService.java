package com.tracker.service;

import com.tracker.dao.ContactoDao;
import com.tracker.model.Contacto;
import java.time.LocalDate;
import java.util.List;

public class ContactoService {

    private final ContactoDao contactoDao = new ContactoDao();

    public List<Contacto> listar() {
        return contactoDao.listar();
    }

    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        return contactoDao.listarPorEmpresa(idEmpresa);
    }

    public Contacto guardar(Contacto contacto) {
        if (contacto == null) {
            throw new IllegalArgumentException("El contacto no puede ser nulo");
        }
        if (contacto.getNombre() == null || contacto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del contacto es obligatorio");
        }
        if (contacto.getEmpresaActual() == null) {
            throw new IllegalArgumentException("Selecciona una empresa actual para el contacto");
        }
        if (contacto.getFechaContacto() == null) {
            contacto.setFechaContacto(LocalDate.now());
        }
        contacto.setNombre(contacto.getNombre().trim());
        contacto.setEmail(contacto.getEmail() != null ? contacto.getEmail().trim() : "");
        contacto.setTelefono(contacto.getTelefono() != null ? contacto.getTelefono().trim() : "");
        contacto.setPuesto(contacto.getPuesto() != null ? contacto.getPuesto().trim() : "");
        return contactoDao.guardar(contacto);
    }

    public void borrar(int id) {
        contactoDao.borrar(id);
    }
}
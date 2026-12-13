package com.tracker.service;

import com.tracker.dao.EmpresaDao;
import com.tracker.model.Empresa;
import java.util.List;

public class EmpresaService {

    private final EmpresaDao empresaDao = new EmpresaDao();

    public List<Empresa> listar() {
        return empresaDao.listar();
    }

    public Empresa buscarPorId(int id) {
        return empresaDao.buscarPorId(id);
    }

    public Empresa guardar(Empresa empresa) {
        if (empresa == null) {
            throw new IllegalArgumentException("La empresa no puede ser nula");
        }
        if (empresa.getNombre() == null || empresa.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio");
        }
        if (empresa.getSector() == null || empresa.getSector().isBlank()) {
            throw new IllegalArgumentException("El sector es obligatorio");
        }
        if (empresa.getWeb() != null && !empresa.getWeb().isBlank() && !empresa.getWeb().startsWith("http")) {
            throw new IllegalArgumentException("La web debe empezar por http o https");
        }
        if (empresa.getFechaRegistro() == null) {
            empresa.setFechaRegistro(java.time.LocalDate.now());
        }
        empresa.setNombre(empresa.getNombre().trim());
        empresa.setSector(empresa.getSector().trim());
        empresa.setWeb(empresa.getWeb() != null ? empresa.getWeb().trim() : "");
        return empresaDao.guardar(empresa);
    }

    public void borrar(int id) {
        empresaDao.borrar(id);
    }
}
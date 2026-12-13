package com.tracker.service;

import com.tracker.dao.EstadisticasDao;
import com.tracker.model.EstadisticaEmpresa;
import com.tracker.model.EstadisticaEstado;
import com.tracker.model.EstadisticaMes;
import java.util.List;

public class EstadisticasService {

    private final EstadisticasDao estadisticasDao = new EstadisticasDao();

    public List<EstadisticaEmpresa> ofertasPorEmpresa() {
        return estadisticasDao.ofertasPorEmpresa();
    }

    public List<EstadisticaEstado> estadisticasPorEstado() {
        return estadisticasDao.estadisticasPorEstado();
    }

    public double porcentajeExitoAceptadas() {
        return estadisticasDao.porcentajeExitoAceptadas();
    }

    public List<EstadisticaMes> ofertasPorMes() {
        return estadisticasDao.ofertasPorMes();
    }
}
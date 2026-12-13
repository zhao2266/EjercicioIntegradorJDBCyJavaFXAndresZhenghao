package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.EstadisticaEmpresa;
import com.tracker.model.EstadisticaEstado;
import com.tracker.model.EstadisticaMes;
import com.tracker.service.EstadisticasService;
import com.tracker.util.Alertas;
import java.util.Locale;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class EstadisticasController {

    @FXML
    private Label lblExito;

    @FXML
    private TableView<EstadisticaEmpresa> tablaPorEmpresa;

    @FXML
    private TableColumn<EstadisticaEmpresa, String> colEmpresa;

    @FXML
    private TableColumn<EstadisticaEmpresa, Number> colTotalEmpresa;

    @FXML
    private TableView<EstadisticaEstado> tablaPorEstado;

    @FXML
    private TableColumn<EstadisticaEstado, String> colEstado;

    @FXML
    private TableColumn<EstadisticaEstado, Number> colCantidadEstado;

    @FXML
    private TableColumn<EstadisticaEstado, Number> colPorcentajeEstado;

    @FXML
    private TableView<EstadisticaMes> tablaPorMes;

    @FXML
    private TableColumn<EstadisticaMes, String> colMes;

    @FXML
    private TableColumn<EstadisticaMes, Number> colCantidadMes;

    @FXML
    private BarChart<String, Number> graficoEmpresa;

    private final EstadisticasService estadisticasService = new EstadisticasService();
    private final ObservableList<EstadisticaEmpresa> datosEmpresa = FXCollections.observableArrayList();
    private final ObservableList<EstadisticaEstado> datosEstado = FXCollections.observableArrayList();
    private final ObservableList<EstadisticaMes> datosMes = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().empresa()));
        colTotalEmpresa.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().totalOfertas()));
        tablaPorEmpresa.setItems(datosEmpresa);

        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().estado()));
        colCantidadEstado.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().cantidad()));
        colPorcentajeEstado.setCellValueFactory(c -> new SimpleDoubleProperty(
                Math.round(c.getValue().porcentaje() * 100.0) / 100.0));
        tablaPorEstado.setItems(datosEstado);

        colMes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().mes()));
        colCantidadMes.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().cantidad()));
        tablaPorMes.setItems(datosMes);

        refrescar();
    }

    @FXML
    private void refrescar() {
        try {
            double exito = estadisticasService.porcentajeExitoAceptadas();
            lblExito.setText(String.format(Locale.US, "%.2f %%", exito));

            datosEmpresa.setAll(estadisticasService.ofertasPorEmpresa());
            datosEstado.setAll(estadisticasService.estadisticasPorEstado());
            datosMes.setAll(estadisticasService.ofertasPorMes());

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Ofertas");
            for (EstadisticaEmpresa item : datosEmpresa) {
                serie.getData().add(new XYChart.Data<>(item.empresa(), item.totalOfertas()));
            }
            graficoEmpresa.getData().setAll(serie);
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void volver() {
        App.cambiarEscena("listado.fxml");
    }
}
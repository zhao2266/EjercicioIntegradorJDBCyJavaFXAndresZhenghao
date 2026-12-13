package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.Empresa;
import com.tracker.model.Oferta;
import com.tracker.service.EmpresaService;
import com.tracker.service.OfertaService;
import com.tracker.util.Alertas;
import com.tracker.util.Campos;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class FormularioOfertaController {

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtTitulo;

    @FXML
    private ChoiceBox<Empresa> cmbEmpresa;

    @FXML
    private ChoiceBox<String> cmbEstado;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private TextField txtSalario;

    @FXML
    private TextField txtEnlace;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Button btnGuardar;

    private final OfertaService ofertaService = new OfertaService();
    private final EmpresaService empresaService = new EmpresaService();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();
    private Oferta ofertaActual;

    @FXML
    private void initialize() {
        cmbEmpresa.setItems(empresas);
        cmbEstado.setItems(FXCollections.observableArrayList(Oferta.ESTADOS));
        cmbEstado.setValue("pendiente");
        dpFecha.setValue(LocalDate.now());

        try {
            empresas.setAll(empresaService.listar());
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }

        btnGuardar.disableProperty().bind(
                txtTitulo.textProperty().isEmpty()
                        .or(cmbEmpresa.valueProperty().isNull())
                        .or(cmbEstado.valueProperty().isNull())
                        .or(dpFecha.valueProperty().isNull()));
    }

    public void cargar(Oferta oferta) {
        if (oferta == null) {
            this.ofertaActual = null;
            return;
        }
        Oferta cargada = ofertaService.buscarConRelaciones(oferta.getId());
        this.ofertaActual = cargada != null ? cargada : oferta;

        lblTitulo.setText("Editar candidatura");
        txtTitulo.setText(this.ofertaActual.getTitulo());
        cmbEmpresa.setValue(this.ofertaActual.getEmpresa());
        cmbEstado.setValue(this.ofertaActual.getEstado());
        dpFecha.setValue(this.ofertaActual.getFechaPostulacion());
        txtSalario.setText(this.ofertaActual.getSalario() > 0 ? String.valueOf(this.ofertaActual.getSalario()) : "");
        txtEnlace.setText(this.ofertaActual.getEnlace());
        txtDescripcion.setText(this.ofertaActual.getDescripcion());
    }

    @FXML
    private void guardar() {
        try {
            Oferta objetivo = ofertaActual != null ? ofertaActual : new Oferta();
            objetivo.setTitulo(txtTitulo.getText().trim());
            objetivo.setEmpresa(cmbEmpresa.getValue());
            objetivo.setEstado(cmbEstado.getValue());
            objetivo.setFechaPostulacion(dpFecha.getValue());
            objetivo.setSalario(Campos.decimal(txtSalario.getText(), "salario"));
            objetivo.setEnlace(txtEnlace.getText());
            objetivo.setDescripcion(txtDescripcion.getText());

            ofertaService.guardar(objetivo);
            App.cambiarEscena("listado.fxml");
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        App.cambiarEscena("listado.fxml");
    }
}
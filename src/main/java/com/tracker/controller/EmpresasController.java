package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.Empresa;
import com.tracker.service.EmpresaService;
import com.tracker.util.Alertas;
import java.time.LocalDate;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class EmpresasController {

    @FXML
    private TableView<Empresa> tablaEmpresas;

    @FXML
    private TableColumn<Empresa, String> colNombre;

    @FXML
    private TableColumn<Empresa, String> colSector;

    @FXML
    private TableColumn<Empresa, String> colWeb;

    @FXML
    private TableColumn<Empresa, LocalDate> colRegistro;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtSector;

    @FXML
    private TextField txtWeb;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnEliminar;

    private final EmpresaService empresaService = new EmpresaService();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colSector.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSector()));
        colWeb.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWeb()));
        colRegistro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFechaRegistro()));

        tablaEmpresas.setItems(empresas);
        tablaEmpresas.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> mostrarEmpresa(newVal));

        btnGuardar.disableProperty().bind(
                txtNombre.textProperty().isEmpty().or(txtSector.textProperty().isEmpty()));
        btnEliminar.disableProperty().bind(
                tablaEmpresas.getSelectionModel().selectedItemProperty().isNull());

        cargar();
    }

    @FXML
    private void guardar() {
        Empresa seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        Empresa objetivo = seleccionada != null ? seleccionada : new Empresa();
        objetivo.setNombre(txtNombre.getText().trim());
        objetivo.setSector(txtSector.getText().trim());
        objetivo.setWeb(txtWeb.getText().trim());
        if (objetivo.getFechaRegistro() == null) {
            objetivo.setFechaRegistro(LocalDate.now());
        }

        try {
            empresaService.guardar(objetivo);
            cargar();
            nueva();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void nueva() {
        tablaEmpresas.getSelectionModel().clearSelection();
        mostrarEmpresa(null);
    }

    @FXML
    private void eliminar() {
        Empresa seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.error("Selecciona una empresa");
            return;
        }
        if (!Alertas.confirmar("Se eliminará \"" + seleccionada.getNombre() + "\" junto con sus ofertas y contactos")) {
            return;
        }
        try {
            empresaService.borrar(seleccionada.getId());
            cargar();
            nueva();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void volver() {
        App.cambiarEscena("listado.fxml");
    }

    private void cargar() {
        try {
            empresas.setAll(empresaService.listar());
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void mostrarEmpresa(Empresa empresa) {
        if (empresa == null) {
            txtNombre.clear();
            txtSector.clear();
            txtWeb.clear();
        } else {
            txtNombre.setText(empresa.getNombre());
            txtSector.setText(empresa.getSector());
            txtWeb.setText(empresa.getWeb());
        }
    }
}
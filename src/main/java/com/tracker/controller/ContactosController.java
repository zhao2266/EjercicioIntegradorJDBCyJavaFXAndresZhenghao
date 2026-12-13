package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.Contacto;
import com.tracker.model.Empresa;
import com.tracker.service.ContactoService;
import com.tracker.service.EmpresaService;
import com.tracker.util.Alertas;
import java.time.LocalDate;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ContactosController {

    @FXML
    private TableView<Contacto> tablaContactos;

    @FXML
    private TableColumn<Contacto, String> colNombre;

    @FXML
    private TableColumn<Contacto, String> colEmpresa;

    @FXML
    private TableColumn<Contacto, String> colPuesto;

    @FXML
    private TableColumn<Contacto, String> colEmail;

    @FXML
    private TableColumn<Contacto, String> colTelefono;

    @FXML
    private TableColumn<Contacto, LocalDate> colFecha;

    @FXML
    private TextField txtNombre;

    @FXML
    private ChoiceBox<Empresa> cmbEmpresa;

    @FXML
    private TextField txtPuesto;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtTelefono;

    @FXML
    private DatePicker dpFechaContacto;

    @FXML
    private TextArea txtNotas;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnEliminar;

    private final ContactoService contactoService = new ContactoService();
    private final EmpresaService empresaService = new EmpresaService();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEmpresaActual() != null ? c.getValue().getEmpresaActual().getNombre() : ""));
        colPuesto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPuesto()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colFecha.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFechaContacto()));

        tablaContactos.setItems(contactos);
        cmbEmpresa.setItems(empresas);
        dpFechaContacto.setValue(LocalDate.now());

        tablaContactos.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> mostrarContacto(newVal));

        btnGuardar.disableProperty().bind(
                txtNombre.textProperty().isEmpty()
                        .or(cmbEmpresa.valueProperty().isNull()));
        btnEliminar.disableProperty().bind(
                tablaContactos.getSelectionModel().selectedItemProperty().isNull());

        cargarEmpresas();
        cargarContactos();
    }

    @FXML
    private void guardar() {
        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        Contacto objetivo = seleccionado != null ? seleccionado : new Contacto();
        objetivo.setNombre(txtNombre.getText().trim());
        objetivo.setEmpresaActual(cmbEmpresa.getValue());
        objetivo.setPuesto(txtPuesto.getText().trim());
        objetivo.setEmail(txtEmail.getText().trim());
        objetivo.setTelefono(txtTelefono.getText().trim());
        objetivo.setFechaContacto(dpFechaContacto.getValue() != null ? dpFechaContacto.getValue() : LocalDate.now());
        objetivo.setNotas(txtNotas.getText());

        try {
            contactoService.guardar(objetivo);
            cargarContactos();
            nuevo();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void nuevo() {
        tablaContactos.getSelectionModel().clearSelection();
        mostrarContacto(null);
    }

    @FXML
    private void eliminar() {
        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.error("Selecciona un contacto");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar el contacto \"" + seleccionado.getNombre() + "\"?")) {
            return;
        }
        try {
            contactoService.borrar(seleccionado.getId());
            cargarContactos();
            nuevo();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void volver() {
        App.cambiarEscena("listado.fxml");
    }

    private void cargarEmpresas() {
        try {
            empresas.setAll(empresaService.listar());
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void cargarContactos() {
        try {
            contactos.setAll(contactoService.listar());
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void mostrarContacto(Contacto contacto) {
        if (contacto == null) {
            txtNombre.clear();
            cmbEmpresa.setValue(null);
            txtPuesto.clear();
            txtEmail.clear();
            txtTelefono.clear();
            dpFechaContacto.setValue(LocalDate.now());
            txtNotas.clear();
        } else {
            txtNombre.setText(contacto.getNombre());
            cmbEmpresa.setValue(contacto.getEmpresaActual());
            txtPuesto.setText(contacto.getPuesto());
            txtEmail.setText(contacto.getEmail());
            txtTelefono.setText(contacto.getTelefono());
            dpFechaContacto.setValue(contacto.getFechaContacto());
            txtNotas.setText(contacto.getNotas());
        }
    }
}
package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.Empresa;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;
import com.tracker.service.EmpresaService;
import com.tracker.service.OfertaService;
import com.tracker.util.Alertas;
import com.tracker.util.Campos;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

public class ListadoController {

    @FXML
    private TextField txtTitulo;

    @FXML
    private ChoiceBox<Empresa> cmbEmpresa;

    @FXML
    private ChoiceBox<String> cmbEstado;

    @FXML
    private TextField txtSalarioMinimo;

    @FXML
    private DatePicker dpDesde;

    @FXML
    private ChoiceBox<String> cmbNuevoEstado;

    @FXML
    private TableView<Oferta> tablaOfertas;

    @FXML
    private TableColumn<Oferta, String> colTitulo;

    @FXML
    private TableColumn<Oferta, String> colEmpresa;

    @FXML
    private TableColumn<Oferta, String> colEstado;

    @FXML
    private TableColumn<Oferta, LocalDate> colFecha;

    @FXML
    private TableColumn<Oferta, Number> colSalario;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnDetalle;

    @FXML
    private Button btnBorrar;

    @FXML
    private Button btnCambiarEstado;

    private final OfertaService ofertaService = new OfertaService();
    private final EmpresaService empresaService = new EmpresaService();
    private final ObservableList<Oferta> ofertas = FXCollections.observableArrayList();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEmpresa() != null ? c.getValue().getEmpresa().getNombre() : ""));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colFecha.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFechaPostulacion()));
        colSalario.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getSalario()));

        tablaOfertas.setItems(ofertas);
        cmbEmpresa.setItems(empresas);
        cmbEstado.setItems(FXCollections.observableArrayList(Oferta.ESTADOS));
        cmbNuevoEstado.setItems(FXCollections.observableArrayList(Oferta.ESTADOS));

        btnEditar.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());
        btnDetalle.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());
        btnBorrar.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());
        btnCambiarEstado.disableProperty().bind(
                tablaOfertas.getSelectionModel().selectedItemProperty().isNull()
                        .or(cmbNuevoEstado.valueProperty().isNull()));

        cargarEmpresas();
        filtrar();
    }

    @FXML
    private void filtrar() {
        try {
            FiltroOferta filtro = new FiltroOferta(
                    cmbEmpresa.getValue(),
                    cmbEstado.getValue(),
                    Campos.decimal(txtSalarioMinimo.getText(), "salario mínimo"),
                    dpDesde.getValue(),
                    txtTitulo.getText()
            );
            ofertas.setAll(ofertaService.listar(filtro));
        } catch (IllegalArgumentException | RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtTitulo.clear();
        cmbEmpresa.setValue(null);
        cmbEstado.setValue(null);
        txtSalarioMinimo.clear();
        dpDesde.setValue(null);
        filtrar();
    }

    @FXML
    private void nueva() {
        FormularioOfertaController controller = App.cambiarEscena("formulario_oferta.fxml");
        controller.cargar(null);
    }

    @FXML
    private void editar() {
        Oferta oferta = seleccionada();
        if (oferta == null) {
            return;
        }
        FormularioOfertaController controller = App.cambiarEscena("formulario_oferta.fxml");
        controller.cargar(oferta);
    }

    @FXML
    private void verDetalle() {
        Oferta oferta = seleccionada();
        if (oferta == null) {
            return;
        }
        DetalleController controller = App.cambiarEscena("detalle.fxml");
        controller.cargar(oferta.getId());
    }

    @FXML
    private void borrar() {
        Oferta oferta = seleccionada();
        if (oferta == null) {
            return;
        }
        if (!Alertas.confirmar("¿Eliminar la candidatura \"" + oferta.getTitulo() + "\"?")) {
            return;
        }
        try {
            ofertaService.borrar(oferta.getId());
            filtrar();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void cambiarEstado() {
        Oferta oferta = seleccionada();
        if (oferta == null) {
            return;
        }
        String estado = cmbNuevoEstado.getValue();
        if (estado == null) {
            Alertas.error("Elige el nuevo estado");
            return;
        }
        try {
            ofertaService.cambiarEstado(oferta.getId(), estado);
            filtrar();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void importar() {
        FileChooser selector = new FileChooser();
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File archivo = selector.showOpenDialog(tablaOfertas.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            int total = ofertaService.importarCsv(archivo.toPath());
            cargarEmpresas();
            filtrar();
            Alertas.info("Candidaturas importadas: " + total);
        } catch (IOException | RuntimeException e) {
            Alertas.error("No se pudo importar el archivo: " + e.getMessage());
        }
    }

    @FXML
    private void irEmpresas() {
        App.cambiarEscena("empresas.fxml");
    }

    @FXML
    private void irContactos() {
        App.cambiarEscena("contactos.fxml");
    }

    @FXML
    private void irEstadisticas() {
        App.cambiarEscena("estadisticas.fxml");
    }

    private void cargarEmpresas() {
        try {
            empresas.setAll(empresaService.listar());
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private Oferta seleccionada() {
        Oferta oferta = tablaOfertas.getSelectionModel().getSelectedItem();
        if (oferta == null) {
            Alertas.error("Selecciona una candidatura de la tabla");
        }
        return oferta;
    }
}
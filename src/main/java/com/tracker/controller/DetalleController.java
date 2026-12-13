package com.tracker.controller;

import com.tracker.App;
import com.tracker.model.Contacto;
import com.tracker.model.Entrevista;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;
import com.tracker.service.ContactoService;
import com.tracker.service.EntrevistaService;
import com.tracker.service.NotaService;
import com.tracker.service.OfertaService;
import com.tracker.service.OllamaService;
import com.tracker.util.Alertas;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DetalleController {

    @FXML
    private Label lblTitulo;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblFecha;

    @FXML
    private Label lblSalario;

    @FXML
    private Label lblEnlace;

    @FXML
    private Label lblDescripcion;

    @FXML
    private Label lblEmpresa;

    @FXML
    private Label lblSector;

    @FXML
    private Label lblWeb;

    @FXML
    private Button btnAsistenteIa;

    @FXML
    private TableView<Entrevista> tablaEntrevistas;

    @FXML
    private TableColumn<Entrevista, LocalDate> colFechaEntrevista;

    @FXML
    private TableColumn<Entrevista, String> colTipoEntrevista;

    @FXML
    private TableColumn<Entrevista, String> colResultadoEntrevista;

    @FXML
    private TableColumn<Entrevista, String> colNotasEntrevista;

    @FXML
    private DatePicker dpFechaEntrevista;

    @FXML
    private ChoiceBox<String> cmbTipoEntrevista;

    @FXML
    private ChoiceBox<String> cmbResultadoEntrevista;

    @FXML
    private TextArea txtNotasEntrevista;

    @FXML
    private Button btnGuardarEntrevista;

    @FXML
    private Button btnBorrarEntrevista;

    @FXML
    private TableView<Nota> tablaNotas;

    @FXML
    private TableColumn<Nota, LocalDate> colFechaNota;

    @FXML
    private TableColumn<Nota, String> colContenidoNota;

    @FXML
    private DatePicker dpFechaNota;

    @FXML
    private TextArea txtContenidoNota;

    @FXML
    private Button btnGuardarNota;

    @FXML
    private Button btnBorrarNota;

    private final OfertaService ofertaService = new OfertaService();
    private final EntrevistaService entrevistaService = new EntrevistaService();
    private final NotaService notaService = new NotaService();
    private final ContactoService contactoService = new ContactoService();
    private final OllamaService ollamaService = new OllamaService();

    private final ObservableList<Entrevista> entrevistas = FXCollections.observableArrayList();
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();
    private Oferta oferta;

    @FXML
    private void initialize() {
        colFechaEntrevista.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFecha()));
        colTipoEntrevista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colResultadoEntrevista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultado()));
        colNotasEntrevista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotas()));
        tablaEntrevistas.setItems(entrevistas);

        cmbTipoEntrevista.setItems(FXCollections.observableArrayList(Entrevista.TIPOS));
        cmbResultadoEntrevista.setItems(FXCollections.observableArrayList(Entrevista.RESULTADOS));

        tablaEntrevistas.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> mostrarEntrevista(newVal));

        btnGuardarEntrevista.disableProperty().bind(
                dpFechaEntrevista.valueProperty().isNull()
                        .or(cmbTipoEntrevista.valueProperty().isNull())
                        .or(cmbResultadoEntrevista.valueProperty().isNull()));
        btnBorrarEntrevista.disableProperty().bind(
                tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull());

        colFechaNota.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFecha()));
        colContenidoNota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getContenido()));
        tablaNotas.setItems(notas);
        dpFechaNota.setValue(LocalDate.now());

        tablaNotas.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> mostrarNota(newVal));

        btnGuardarNota.disableProperty().bind(
                dpFechaNota.valueProperty().isNull()
                        .or(txtContenidoNota.textProperty().isEmpty()));
        btnBorrarNota.disableProperty().bind(
                tablaNotas.getSelectionModel().selectedItemProperty().isNull());
    }

    public void cargar(int idOferta) {
        this.oferta = ofertaService.buscarConRelaciones(idOferta);
        if (this.oferta == null) {
            Alertas.error("No se encontró la oferta solicitada");
            volver();
            return;
        }
        lblTitulo.setText(oferta.getTitulo());
        lblEstado.setText(oferta.getEstado());
        lblFecha.setText(oferta.getFechaPostulacion() != null ? oferta.getFechaPostulacion().toString() : "");
        lblSalario.setText(oferta.getSalario() > 0 ? oferta.getSalario() + " EUR" : "No indicado");
        lblEnlace.setText(oferta.getEnlace() != null ? oferta.getEnlace() : "");
        lblDescripcion.setText(oferta.getDescripcion() != null ? oferta.getDescripcion() : "");

        if (oferta.getEmpresa() != null) {
            lblEmpresa.setText(oferta.getEmpresa().getNombre());
            lblSector.setText(oferta.getEmpresa().getSector());
            lblWeb.setText(oferta.getEmpresa().getWeb());
        }
        recargarEntrevistas();
        recargarNotas();
    }

    @FXML
    private void guardarEntrevista() {
        if (oferta == null) {
            return;
        }
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        Entrevista objetivo = seleccionada != null ? seleccionada : new Entrevista();
        objetivo.setOferta(oferta);
        objetivo.setFecha(dpFechaEntrevista.getValue());
        objetivo.setTipo(cmbTipoEntrevista.getValue());
        objetivo.setResultado(cmbResultadoEntrevista.getValue());
        objetivo.setNotas(txtNotasEntrevista.getText());

        try {
            entrevistaService.guardar(objetivo);
            recargarEntrevistas();
            nuevaEntrevista();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void nuevaEntrevista() {
        tablaEntrevistas.getSelectionModel().clearSelection();
        mostrarEntrevista(null);
    }

    @FXML
    private void borrarEntrevista() {
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.error("Selecciona una entrevista");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar la entrevista del " + seleccionada.getFecha() + "?")) {
            return;
        }
        try {
            entrevistaService.borrar(seleccionada.getId());
            recargarEntrevistas();
            nuevaEntrevista();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void guardarNota() {
        if (oferta == null) {
            return;
        }
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        Nota objetivo = seleccionada != null ? seleccionada : new Nota();
        objetivo.setOferta(oferta);
        objetivo.setFecha(dpFechaNota.getValue());
        objetivo.setContenido(txtContenidoNota.getText());

        try {
            notaService.guardar(objetivo);
            recargarNotas();
            nuevaNota();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void nuevaNota() {
        tablaNotas.getSelectionModel().clearSelection();
        mostrarNota(null);
    }

    @FXML
    private void borrarNota() {
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.error("Selecciona una nota");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar la nota seleccionada?")) {
            return;
        }
        try {
            notaService.borrar(seleccionada.getId());
            recargarNotas();
            nuevaNota();
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    @FXML
    private void abrirAsistenteIa() {
        if (oferta == null) {
            return;
        }
        btnAsistenteIa.setDisable(true);
        List<Contacto> contactos = oferta.getEmpresa() != null
                ? contactoService.listarPorEmpresa(oferta.getEmpresa().getId())
                : List.of();
        String resumenNotas = notas.stream()
                .map(n -> "[" + n.getFecha() + "] " + n.getContenido())
                .reduce((a, b) -> a + " | " + b)
                .orElse("");

        Task<String> tarea = new Task<>() {
            @Override
            protected String call() {
                return ollamaService.generarCartaPresentacion(oferta, contactos, resumenNotas);
            }
        };

        tarea.setOnSucceeded(ev -> {
            btnAsistenteIa.setDisable(false);
            mostrarDialogoCarta(tarea.getValue());
        });

        tarea.setOnFailed(ev -> {
            btnAsistenteIa.setDisable(false);
            Throwable ex = tarea.getException();
            Alertas.error(ex != null && ex.getMessage() != null
                    ? ex.getMessage()
                    : "No se pudo comunicar con el asistente IA local.");
        });

        Thread hilo = new Thread(tarea, "ollama-carta-thread");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void mostrarDialogoCarta(String textoCarta) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("carta_presentacion.fxml"));
            Scene scene = new Scene(loader.load());
            if (App.class.getResource("styles.css") != null) {
                scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());
            }
            CartaPresentacionController controller = loader.getController();
            controller.setCarta(textoCarta);

            Stage dialog = new Stage();
            dialog.setTitle("Asistente IA - Carta de Presentación");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(scene);
            dialog.showAndWait();
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el diálogo de carta de presentación: " + e.getMessage());
        }
    }

    @FXML
    private void editar() {
        if (oferta == null) {
            return;
        }
        FormularioOfertaController controller = App.cambiarEscena("formulario_oferta.fxml");
        controller.cargar(oferta);
    }

    @FXML
    private void volver() {
        App.cambiarEscena("listado.fxml");
    }

    private void recargarEntrevistas() {
        try {
            entrevistas.setAll(entrevistaService.listarPorOferta(oferta.getId()));
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void recargarNotas() {
        try {
            notas.setAll(notaService.listarPorOferta(oferta.getId()));
        } catch (RuntimeException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void mostrarEntrevista(Entrevista entrevista) {
        if (entrevista == null) {
            dpFechaEntrevista.setValue(null);
            cmbTipoEntrevista.setValue(null);
            cmbResultadoEntrevista.setValue(null);
            txtNotasEntrevista.clear();
        } else {
            dpFechaEntrevista.setValue(entrevista.getFecha());
            cmbTipoEntrevista.setValue(entrevista.getTipo());
            cmbResultadoEntrevista.setValue(entrevista.getResultado());
            txtNotasEntrevista.setText(entrevista.getNotas());
        }
    }

    private void mostrarNota(Nota nota) {
        if (nota == null) {
            dpFechaNota.setValue(LocalDate.now());
            txtContenidoNota.clear();
        } else {
            dpFechaNota.setValue(nota.getFecha());
            txtContenidoNota.setText(nota.getContenido());
        }
    }
}
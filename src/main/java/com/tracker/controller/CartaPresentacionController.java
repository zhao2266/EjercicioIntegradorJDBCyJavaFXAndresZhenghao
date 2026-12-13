package com.tracker.controller;

import com.tracker.util.Alertas;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class CartaPresentacionController {

    @FXML
    private TextArea txtCarta;

    public void setCarta(String contenido) {
        txtCarta.setText(contenido != null ? contenido : "");
    }

    @FXML
    private void copiarAlPortapapeles() {
        ClipboardContent content = new ClipboardContent();
        content.putString(txtCarta.getText());
        Clipboard.getSystemClipboard().setContent(content);
        Alertas.info("Carta copiada al portapapeles");
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) txtCarta.getScene().getWindow();
        stage.close();
    }
}
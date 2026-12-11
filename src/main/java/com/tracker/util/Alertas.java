package com.tracker.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public final class Alertas {

    private Alertas() {
    }

    public static void error(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }

    public static void info(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje);
        alert.setHeaderText("Información");
        alert.showAndWait();
    }

    public static boolean confirmar(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje);
        alert.setHeaderText("Confirmación");
        return alert.showAndWait()
                .filter(boton -> boton == ButtonType.OK)
                .isPresent();
    }
}
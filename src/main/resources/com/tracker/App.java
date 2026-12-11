package com.tracker;

import com.tracker.util.Alertas;
import com.tracker.util.JpaUtil;
import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) {
        try {
            JpaUtil.getEntityManager().close();
        } catch (RuntimeException e) {
            Alertas.error("No se pudo iniciar Hibernate/JPA: " + e.getMessage());
        }
        stage = primaryStage;
        stage.setTitle("Tracker de Candidaturas v3.0");
        cambiarEscena("listado.fxml");
        stage.show();
    }

    @Override
    public void stop() {
        JpaUtil.close();
    }

    public static <T> T cambiarEscena(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
            Scene scene = new Scene(loader.load());
            String css = App.class.getResource("styles.css") != null
                    ? App.class.getResource("styles.css").toExternalForm()
                    : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }
            stage.setScene(scene);
            stage.centerOnScreen();
            return loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
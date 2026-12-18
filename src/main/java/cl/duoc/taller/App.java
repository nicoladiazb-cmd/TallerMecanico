package cl.duoc.taller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de la aplicacion.
 * HERENCIA: extiende de Application, la clase que exige JavaFX para partir.
 */
public class App extends Application {

    /** Ciclo de vida de JavaFX: launch() termina llamando a start(). */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/principal.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 620);
        scene.getStylesheets().add(App.class.getResource("css/estilos.css").toExternalForm());
        stage.setTitle("Taller Mecánico");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

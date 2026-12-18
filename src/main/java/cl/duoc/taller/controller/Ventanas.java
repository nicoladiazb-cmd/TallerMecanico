package cl.duoc.taller.controller;

import cl.duoc.taller.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Metodos que todos los controladores usan para abrir vistas y mostrar mensajes. */
public final class Ventanas {

    private Ventanas() {
    }

    /** Prepara la carga de una vista de la carpeta view. */
    public static FXMLLoader cargador(String vista) {
        return new FXMLLoader(App.class.getResource("view/" + vista));
    }

    /** Abre una ventana secundaria y espera hasta que el usuario la cierre. */
    public static void abrirModal(Parent contenido, String titulo) {
        Stage ventana = new Stage();
        Scene escena = new Scene(contenido);
        escena.getStylesheets().add(App.class.getResource("css/estilos.css").toExternalForm());
        ventana.setScene(escena);
        ventana.setTitle(titulo);
        ventana.setResizable(false);
        ventana.initModality(Modality.APPLICATION_MODAL); // bloquea la ventana de atras
        ventana.showAndWait();
    }

    public static void error(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText("No se pudo completar la acción");
        alerta.showAndWait();
    }

    public static boolean confirmar(String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText("Confirmar");
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}

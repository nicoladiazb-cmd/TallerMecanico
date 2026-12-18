package cl.duoc.taller.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

/** Controla el menu lateral y cambia la vista que se ve al centro. */
public class PrincipalController {

    @FXML
    private BorderPane panelPrincipal;

    /** JavaFX llama a initialize() solo, apenas termina de cargar el .fxml */
    @FXML
    private void initialize() {
        abrirResumen();
    }

    @FXML
    private void abrirResumen() {
        mostrar("resumen.fxml");
    }

    @FXML
    private void abrirClientes() {
        mostrar("clientes.fxml");
    }

    @FXML
    private void abrirVehiculos() {
        mostrar("vehiculos.fxml");
    }

    @FXML
    private void abrirOrdenes() {
        mostrar("ordenes.fxml");
    }

    private void mostrar(String vista) {
        try {
            Parent contenido = Ventanas.cargador(vista).load();
            panelPrincipal.setCenter(contenido);
        } catch (IOException e) {
            Ventanas.error("No se pudo abrir la vista " + vista);
        }
    }
}

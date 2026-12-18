package cl.duoc.taller.controller;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.util.DatosException;
import cl.duoc.taller.util.Formato;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.Map;

/** Pantalla de inicio: cuenta las ordenes y muestra lo facturado. */
public class ResumenController {

    @FXML
    private Label lblPendientes;
    @FXML
    private Label lblEnProceso;
    @FXML
    private Label lblEntregadas;
    @FXML
    private Label lblTotal;
    @FXML
    private ListView<String> listaTotales;

    @FXML
    private void initialize() {
        OrdenRepository ordenes = Repositorios.ordenes();
        try {
            ordenes.cargar();
        } catch (DatosException e) {
            Ventanas.error(e.getMessage());
        }
        lblPendientes.setText(String.valueOf(ordenes.contarPorEstado(EstadoOrden.PENDIENTE)));
        lblEnProceso.setText(String.valueOf(ordenes.contarPorEstado(EstadoOrden.EN_PROCESO)));
        lblEntregadas.setText(String.valueOf(ordenes.contarPorEstado(EstadoOrden.ENTREGADA)));

        int total = 0;
        for (Map.Entry<String, Integer> fila : ordenes.totalPorTipo().entrySet()) {
            listaTotales.getItems().add(fila.getKey() + ": " + Formato.pesos(fila.getValue()));
            total += fila.getValue();
        }
        lblTotal.setText(Formato.pesos(total));
    }
}

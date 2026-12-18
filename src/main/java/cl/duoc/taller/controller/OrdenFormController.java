package cl.duoc.taller.controller;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenTrabajo;
import cl.duoc.taller.model.Vehiculo;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.util.DatosException;
import cl.duoc.taller.util.Formato;
import cl.duoc.taller.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

/** Formulario para crear o editar una orden. Calcula el total en vivo. */
public class OrdenFormController {

    private static final int COSTO_MAXIMO = 10_000_000;
    private static final int DESCUENTO_MAXIMO = 50;

    @FXML
    private ComboBox<Vehiculo> cmbVehiculo;
    @FXML
    private DatePicker dateFecha;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtCosto;
    @FXML
    private TextField txtDescuento;
    @FXML
    private ComboBox<EstadoOrden> cmbEstado;
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblError;

    private OrdenTrabajo original;
    private OrdenTrabajo resultado;

    @FXML
    private void initialize() {
        cmbEstado.getItems().addAll(EstadoOrden.values());
        cmbEstado.setValue(EstadoOrden.PENDIENTE);
        dateFecha.setValue(LocalDate.now());
        txtDescuento.setText("0");

        // Cada vez que cambia uno de estos datos se recalcula el total
        cmbVehiculo.valueProperty().addListener((observable, anterior, nuevo) -> mostrarTotal());
        txtCosto.textProperty().addListener((observable, anterior, nuevo) -> mostrarTotal());
        txtDescuento.textProperty().addListener((observable, anterior, nuevo) -> mostrarTotal());

        try {
            Repositorios.vehiculos().cargar();
            cmbVehiculo.setItems(Repositorios.vehiculos().getLista());
        } catch (DatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    public void setOrden(OrdenTrabajo orden) {
        original = orden;
        if (orden == null) {
            return;
        }
        for (Vehiculo vehiculo : cmbVehiculo.getItems()) {
            if (vehiculo.getId() == orden.getVehiculo().getId()) {
                cmbVehiculo.setValue(vehiculo);
            }
        }
        dateFecha.setValue(orden.getFecha());
        txtDescripcion.setText(orden.getDescripcion());
        txtCosto.setText(String.valueOf(orden.getCostoBase()));
        txtDescuento.setText(String.valueOf(orden.getDescuento()));
        cmbEstado.setValue(orden.getEstado());
    }

    public OrdenTrabajo getResultado() {
        return resultado;
    }

    /** POLIMORFISMO visible: con el mismo costo, el total cambia segun el tipo de vehiculo. */
    private void mostrarTotal() {
        if (cmbVehiculo.getValue() == null || !costoValido() || !descuentoValido()) {
            lblTotal.setText("-");
            return;
        }
        int total = cmbVehiculo.getValue().calcularCosto(leerEntero(txtCosto), leerEntero(txtDescuento));
        lblTotal.setText(Formato.pesos(total));
    }

    @FXML
    private void guardar() {
        String error = validar();
        if (!error.isEmpty()) {
            lblError.setText(error);
            return;
        }
        int id = original == null ? 0 : original.getId();
        OrdenTrabajo orden = new OrdenTrabajo(id, dateFecha.getValue(), txtDescripcion.getText().trim(),
                leerEntero(txtCosto), leerEntero(txtDescuento), cmbEstado.getValue(), cmbVehiculo.getValue());
        try {
            if (original == null) {
                Repositorios.ordenes().agregar(orden);
            } else {
                Repositorios.ordenes().modificar(original, orden);
            }
            resultado = orden;
            cerrar();
        } catch (DatosException e) { // por ejemplo, el vehiculo ya tiene una orden abierta
            lblError.setText(e.getMessage());
        }
    }

    private String validar() {
        if (cmbVehiculo.getValue() == null) {
            return "Seleccione el vehículo.";
        }
        if (dateFecha.getValue() == null || dateFecha.getValue().isAfter(LocalDate.now())) {
            return "La fecha no puede ser futura.";
        }
        if (Validador.estaVacio(txtDescripcion.getText()) || txtDescripcion.getText().trim().length() > 150) {
            return "Describa el trabajo (máximo 150 caracteres).";
        }
        if (!costoValido()) {
            return "El costo base debe ser un número entre 1 y 10000000, sin puntos.";
        }
        if (!descuentoValido()) {
            return "El descuento debe ser un número entre 0 y 50.";
        }
        return "";
    }

    private boolean costoValido() {
        return Validador.esEntero(txtCosto.getText(), 1, COSTO_MAXIMO);
    }

    private boolean descuentoValido() {
        return Validador.esEntero(txtDescuento.getText(), 0, DESCUENTO_MAXIMO);
    }

    private int leerEntero(TextField campo) {
        return Integer.parseInt(campo.getText().trim());
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCosto.getScene().getWindow()).close();
    }
}

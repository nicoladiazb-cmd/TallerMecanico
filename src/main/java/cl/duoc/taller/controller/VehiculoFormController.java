package cl.duoc.taller.controller;

import cl.duoc.taller.model.Auto;
import cl.duoc.taller.model.Camioneta;
import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.model.Moto;
import cl.duoc.taller.model.Vehiculo;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.util.DatosException;
import cl.duoc.taller.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

/** Formulario para crear o editar un vehiculo de cualquier tipo. */
public class VehiculoFormController {

    private static final String AUTO = "Auto";
    private static final String MOTO = "Moto";
    private static final String CAMIONETA = "Camioneta";

    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtPatente;
    @FXML
    private TextField txtMarca;
    @FXML
    private TextField txtModelo;
    @FXML
    private TextField txtAnio;
    @FXML
    private Label lblDetalle;
    @FXML
    private TextField txtDetalle;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private Label lblError;

    private Vehiculo original;
    private Vehiculo resultado;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(AUTO, MOTO, CAMIONETA);
        // Al cambiar el tipo, cambia el texto del ultimo dato que se pide
        cmbTipo.valueProperty().addListener((observable, anterior, tipo) -> actualizarDetalle(tipo));
        cmbTipo.setValue(AUTO);
        try {
            Repositorios.clientes().cargar();
            cmbCliente.setItems(Repositorios.clientes().getLista());
        } catch (DatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    private void actualizarDetalle(String tipo) {
        switch (tipo) {
            case MOTO:
                lblDetalle.setText("Cilindrada (cc)");
                break;
            case CAMIONETA:
                lblDetalle.setText("Carga (kg)");
                break;
            default:
                lblDetalle.setText("N° de puertas");
                break;
        }
    }

    public void setVehiculo(Vehiculo vehiculo) {
        original = vehiculo;
        if (vehiculo == null) {
            return;
        }
        cmbTipo.setValue(vehiculo.getTipo());
        cmbTipo.setDisable(true); // un auto no puede convertirse en moto
        txtPatente.setText(vehiculo.getPatente());
        txtMarca.setText(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        txtAnio.setText(String.valueOf(vehiculo.getAnio()));
        txtDetalle.setText(String.valueOf(obtenerDato(vehiculo)));
        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getId() == vehiculo.getCliente().getId()) {
                cmbCliente.setValue(cliente);
            }
        }
    }

    public Vehiculo getResultado() {
        return resultado;
    }

    @FXML
    private void guardar() {
        String error = validar();
        if (!error.isEmpty()) {
            lblError.setText(error);
            return;
        }
        try {
            Vehiculo vehiculo = crearVehiculo();
            if (original == null) {
                Repositorios.vehiculos().agregar(vehiculo);
            } else {
                Repositorios.vehiculos().modificar(original, vehiculo);
            }
            resultado = vehiculo;
            cerrar();
        } catch (DatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    private String validar() {
        if (!Validador.esPatente(limpiarPatente())) {
            return "La patente no es válida. Ejemplos: ABCD12, AB1234 o ABC12.";
        }
        if (Validador.estaVacio(txtMarca.getText()) || txtMarca.getText().trim().length() > 40) {
            return "Ingrese la marca (máximo 40 caracteres).";
        }
        if (Validador.estaVacio(txtModelo.getText()) || txtModelo.getText().trim().length() > 40) {
            return "Ingrese el modelo (máximo 40 caracteres).";
        }
        int anioMaximo = LocalDate.now().getYear() + 1;
        if (!Validador.esEntero(txtAnio.getText(), 1950, anioMaximo)) {
            return "El año debe ser un número entre 1950 y " + anioMaximo + ".";
        }
        String errorDetalle = validarDetalle();
        if (!errorDetalle.isEmpty()) {
            return errorDetalle;
        }
        if (cmbCliente.getValue() == null) {
            return "Seleccione el dueño del vehículo.";
        }
        return "";
    }

    private String validarDetalle() {
        String dato = txtDetalle.getText();
        if (cmbTipo.getValue().equals(AUTO) && !Validador.esEntero(dato, 2, 5)) {
            return "El número de puertas debe estar entre 2 y 5.";
        }
        if (cmbTipo.getValue().equals(MOTO) && !Validador.esEntero(dato, 50, 3000)) {
            return "La cilindrada debe estar entre 50 y 3000 cc.";
        }
        if (cmbTipo.getValue().equals(CAMIONETA) && !Validador.esEntero(dato, 100, 5000)) {
            return "La capacidad de carga debe estar entre 100 y 5000 kg.";
        }
        return "";
    }

    /** POLIMORFISMO: retorna un Vehiculo, pero el objeto real es de una clase hija. */
    private Vehiculo crearVehiculo() {
        int id = original == null ? 0 : original.getId();
        String patente = limpiarPatente();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        int anio = Integer.parseInt(txtAnio.getText().trim());
        int dato = Integer.parseInt(txtDetalle.getText().trim());
        Cliente cliente = cmbCliente.getValue();

        switch (cmbTipo.getValue()) {
            case MOTO:
                return new Moto(id, patente, marca, modelo, anio, cliente, dato);
            case CAMIONETA:
                return new Camioneta(id, patente, marca, modelo, anio, cliente, dato);
            default:
                return new Auto(id, patente, marca, modelo, anio, cliente, dato);
        }
    }

    private int obtenerDato(Vehiculo vehiculo) {
        if (vehiculo instanceof Auto) {
            return ((Auto) vehiculo).getNumeroPuertas();
        }
        if (vehiculo instanceof Moto) {
            return ((Moto) vehiculo).getCilindrada();
        }
        return ((Camioneta) vehiculo).getCapacidadCarga();
    }

    private String limpiarPatente() {
        return txtPatente.getText().replace("-", "").replace(" ", "").toUpperCase();
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtPatente.getScene().getWindow()).close();
    }
}

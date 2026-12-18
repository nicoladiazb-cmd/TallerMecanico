package cl.duoc.taller.controller;

import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.util.DatosException;
import cl.duoc.taller.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Formulario para crear o editar un cliente. */
public class ClienteFormController {

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Label lblError;

    private Cliente original;  // null si es un cliente nuevo
    private Cliente resultado; // null si el usuario cancela

    /** Recibe los datos desde el listado. */
    public void setCliente(Cliente cliente) {
        original = cliente;
        if (cliente != null) {
            txtRut.setText(cliente.getRut());
            txtNombre.setText(cliente.getNombre());
            txtTelefono.setText(cliente.getTelefono());
        }
    }

    /** Devuelve al listado el cliente guardado. */
    public Cliente getResultado() {
        return resultado;
    }

    @FXML
    private void guardar() {
        String rut = Validador.limpiarRut(txtRut.getText());
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();

        String error = validar(rut, nombre, telefono);
        if (!error.isEmpty()) {
            lblError.setText(error);
            return; // no se guarda nada si hay un error
        }

        try {
            Cliente cliente = new Cliente(rut, nombre, telefono);
            if (original == null) {
                Repositorios.clientes().agregar(cliente);
            } else {
                cliente.setId(original.getId());
                Repositorios.clientes().modificar(original, cliente);
            }
            resultado = cliente;
            cerrar();
        } catch (DatosException e) { // por ejemplo, RUT repetido
            lblError.setText(e.getMessage());
        }
    }

    /** Retorna el mensaje de error, o un texto vacio si todo esta bien. */
    private String validar(String rut, String nombre, String telefono) {
        if (Validador.estaVacio(rut)) {
            return "Ingrese el RUT.";
        }
        if (!Validador.esRut(rut)) {
            return "El RUT no es válido. Use el formato 12345678-5.";
        }
        if (Validador.estaVacio(nombre)) {
            return "Ingrese el nombre.";
        }
        if (nombre.length() > 80) {
            return "El nombre no puede superar los 80 caracteres.";
        }
        if (!Validador.esTelefono(telefono)) {
            return "El teléfono debe tener 9 dígitos, sin espacios.";
        }
        return "";
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}

package cl.duoc.taller.controller;

import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.model.Vehiculo;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.repository.Repository;
import cl.duoc.taller.util.DatosException;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/** Controla el listado de vehiculos: mostrar, buscar, agregar, editar y eliminar. */
public class VehiculosController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Vehiculo> tabla;
    @FXML
    private TableColumn<Vehiculo, String> colPatente;
    @FXML
    private TableColumn<Vehiculo, String> colTipo;
    @FXML
    private TableColumn<Vehiculo, String> colMarca;
    @FXML
    private TableColumn<Vehiculo, String> colModelo;
    @FXML
    private TableColumn<Vehiculo, Integer> colAnio;
    @FXML
    private TableColumn<Vehiculo, String> colDetalle;
    @FXML
    private TableColumn<Vehiculo, Cliente> colCliente;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblMensaje;

    // El controlador solo conoce el Repository: aqui no hay SQL
    private final Repository<Vehiculo> repositorio = Repositorios.vehiculos();

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarBusqueda();

        // Editar y Eliminar se desactivan si no hay una fila seleccionada
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        try {
            repositorio.cargar();
        } catch (DatosException e) {
            Ventanas.error(e.getMessage());
        }
    }

    /** PropertyValueFactory("patente") llama al getter correspondiente de cada objeto. */
    private void configurarColumnas() {
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalle"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        // colTipo y colDetalle son POLIMORFISMO: cada fila responde segun sea Auto, Moto o Camioneta
    }

    /** Filtra en tiempo real: se ejecuta con cada letra que se escribe. */
    private void configurarBusqueda() {
        FilteredList<Vehiculo> filtrados = new FilteredList<>(repositorio.getLista());
        txtBuscar.textProperty().addListener((observable, anterior, texto) ->
                filtrados.setPredicate(vehiculo -> coincide(vehiculo, texto.trim().toLowerCase())));

        SortedList<Vehiculo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty()); // ordenar con clic en la columna
        tabla.setItems(ordenados);
    }

    private boolean coincide(Vehiculo vehiculo, String texto) {
        return vehiculo.getPatente().toLowerCase().contains(texto)
                || vehiculo.getTipo().toLowerCase().contains(texto)
                || vehiculo.getMarca().toLowerCase().contains(texto)
                || vehiculo.getModelo().toLowerCase().contains(texto)
                || vehiculo.getCliente().getNombre().toLowerCase().contains(texto);
    }

    @FXML
    private void agregar() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        abrirFormulario(tabla.getSelectionModel().getSelectedItem());
    }

    /** Abre la ventana secundaria, le pasa el vehiculo y recibe el resultado. */
    private void abrirFormulario(Vehiculo vehiculo) {
        try {
            FXMLLoader cargador = Ventanas.cargador("vehiculo_form.fxml");
            Parent contenido = cargador.load();
            VehiculoFormController formulario = cargador.getController();
            formulario.setVehiculo(vehiculo); // datos de ida
            Ventanas.abrirModal(contenido, vehiculo == null ? "Nuevo vehículo" : "Editar vehículo");

            Vehiculo guardado = formulario.getResultado(); // datos de vuelta
            if (guardado != null) {
                tabla.getSelectionModel().select(guardado);
                lblMensaje.setText("Vehículo guardado.");
            }
        } catch (IOException e) {
            Ventanas.error("No se pudo abrir el formulario.");
        }
    }

    @FXML
    private void eliminar() {
        Vehiculo vehiculo = tabla.getSelectionModel().getSelectedItem();
        if (!Ventanas.confirmar("¿Eliminar el vehículo " + vehiculo.getPatente() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(vehiculo, vehiculo.getId());
            lblMensaje.setText("Vehículo eliminado.");
        } catch (DatosException e) {
            Ventanas.error(e.getMessage());
        }
    }
}

package cl.duoc.taller.controller;

import cl.duoc.taller.model.Cliente;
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

/** Controla el listado de clientes: mostrar, buscar, agregar, editar y eliminar. */
public class ClientesController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Cliente> tabla;
    @FXML
    private TableColumn<Cliente, String> colRut;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, String> colTelefono;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblMensaje;

    // El controlador solo conoce el Repository: aqui no hay SQL
    private final Repository<Cliente> repositorio = Repositorios.clientes();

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

    /** PropertyValueFactory("rut") llama al getter correspondiente de cada objeto. */
    private void configurarColumnas() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
    }

    /** Filtra en tiempo real: se ejecuta con cada letra que se escribe. */
    private void configurarBusqueda() {
        FilteredList<Cliente> filtrados = new FilteredList<>(repositorio.getLista());
        txtBuscar.textProperty().addListener((observable, anterior, texto) ->
                filtrados.setPredicate(cliente -> coincide(cliente, texto.trim().toLowerCase())));

        SortedList<Cliente> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty()); // ordenar con clic en la columna
        tabla.setItems(ordenados);
    }

    private boolean coincide(Cliente cliente, String texto) {
        return cliente.getRut().toLowerCase().contains(texto)
                || cliente.getNombre().toLowerCase().contains(texto)
                || cliente.getTelefono().contains(texto);
    }

    @FXML
    private void agregar() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        abrirFormulario(tabla.getSelectionModel().getSelectedItem());
    }

    /** Abre la ventana secundaria, le pasa el cliente y recibe el resultado. */
    private void abrirFormulario(Cliente cliente) {
        try {
            FXMLLoader cargador = Ventanas.cargador("cliente_form.fxml");
            Parent contenido = cargador.load();
            ClienteFormController formulario = cargador.getController();
            formulario.setCliente(cliente); // datos de ida
            Ventanas.abrirModal(contenido, cliente == null ? "Nuevo cliente" : "Editar cliente");

            Cliente guardado = formulario.getResultado(); // datos de vuelta
            if (guardado != null) {
                tabla.getSelectionModel().select(guardado);
                lblMensaje.setText("Cliente guardado.");
            }
        } catch (IOException e) {
            Ventanas.error("No se pudo abrir el formulario.");
        }
    }

    @FXML
    private void eliminar() {
        Cliente cliente = tabla.getSelectionModel().getSelectedItem();
        if (!Ventanas.confirmar("¿Eliminar a " + cliente.getNombre() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(cliente, cliente.getId());
            lblMensaje.setText("Cliente eliminado.");
        } catch (DatosException e) {
            Ventanas.error(e.getMessage());
        }
    }
}

package cl.duoc.taller.controller;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenTrabajo;
import cl.duoc.taller.model.Vehiculo;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.Repositorios;
import cl.duoc.taller.util.DatosException;
import cl.duoc.taller.util.Formato;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.time.LocalDate;

/** Controla el listado de ordenes de trabajo: mostrar, buscar, agregar, editar y eliminar. */
public class OrdenesController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<OrdenTrabajo> tabla;
    @FXML
    private TableColumn<OrdenTrabajo, Integer> colId;
    @FXML
    private TableColumn<OrdenTrabajo, LocalDate> colFecha;
    @FXML
    private TableColumn<OrdenTrabajo, Vehiculo> colVehiculo;
    @FXML
    private TableColumn<OrdenTrabajo, String> colDescripcion;
    @FXML
    private TableColumn<OrdenTrabajo, EstadoOrden> colEstado;
    @FXML
    private TableColumn<OrdenTrabajo, Integer> colDescuento;
    @FXML
    private TableColumn<OrdenTrabajo, Integer> colTotal;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblMensaje;

    // El controlador solo conoce el Repository: aqui no hay SQL
    private final OrdenRepository repositorio = Repositorios.ordenes();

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

    /** PropertyValueFactory("fecha") llama al getter correspondiente de cada objeto. */
    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colVehiculo.setCellValueFactory(new PropertyValueFactory<>("vehiculo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setCellFactory(columna -> new TableCell<>() { // muestra el total como $40.000
            @Override
            protected void updateItem(Integer total, boolean vacia) {
                super.updateItem(total, vacia);
                setText(vacia || total == null ? null : Formato.pesos(total));
            }
        });
    }

    /** Filtra en tiempo real: se ejecuta con cada letra que se escribe. */
    private void configurarBusqueda() {
        FilteredList<OrdenTrabajo> filtrados = new FilteredList<>(repositorio.getLista());
        txtBuscar.textProperty().addListener((observable, anterior, texto) ->
                filtrados.setPredicate(orden -> coincide(orden, texto.trim().toLowerCase())));

        SortedList<OrdenTrabajo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty()); // ordenar con clic en la columna
        tabla.setItems(ordenados);
    }

    private boolean coincide(OrdenTrabajo orden, String texto) {
        return orden.getVehiculo().toString().toLowerCase().contains(texto)
                || orden.getDescripcion().toLowerCase().contains(texto)
                || orden.getEstado().name().toLowerCase().contains(texto);
    }

    @FXML
    private void agregar() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        OrdenTrabajo orden = tabla.getSelectionModel().getSelectedItem();
        if (!orden.estaAbierta()) {
            Ventanas.error("La orden ya fue entregada y no se puede modificar.");
            return;
        }
        abrirFormulario(orden);
    }

    /** Abre la ventana secundaria, le pasa la orden y recibe el resultado. */
    private void abrirFormulario(OrdenTrabajo orden) {
        try {
            FXMLLoader cargador = Ventanas.cargador("orden_form.fxml");
            Parent contenido = cargador.load();
            OrdenFormController formulario = cargador.getController();
            formulario.setOrden(orden); // datos de ida
            Ventanas.abrirModal(contenido, orden == null ? "Nueva orden" : "Editar orden");

            OrdenTrabajo guardado = formulario.getResultado(); // datos de vuelta
            if (guardado != null) {
                tabla.getSelectionModel().select(guardado);
                lblMensaje.setText("Orden guardada.");
            }
        } catch (IOException e) {
            Ventanas.error("No se pudo abrir el formulario.");
        }
    }

    @FXML
    private void eliminar() {
        OrdenTrabajo orden = tabla.getSelectionModel().getSelectedItem();
        if (!Ventanas.confirmar("¿Eliminar la orden N° " + orden.getId() + "?")) {
            return;
        }
        try {
            repositorio.eliminar(orden, orden.getId());
            lblMensaje.setText("Orden eliminada.");
        } catch (DatosException e) {
            Ventanas.error(e.getMessage());
        }
    }
}

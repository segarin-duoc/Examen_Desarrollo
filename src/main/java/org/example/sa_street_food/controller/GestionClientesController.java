package org.example.sa_street_food.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.sa_street_food.model.Cliente;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.util.Optional;

import java.io.IOException;

import org.example.sa_street_food.dao.ClienteDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;

import java.util.Locale;

public class GestionClientesController {

    // Indicadores
    @FXML
    private Label lblTotalClientes;

    // Búsqueda
    @FXML
    private TextField txtBuscarCliente;

    // Tabla
    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, String> colRut;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, String> colTelefono;

    // Botones
    @FXML
    private Button btnNuevoCliente;
    @FXML
    private Button btnModificarCliente;
    @FXML
    private Button btnEliminarCliente;
    @FXML
    private Button btnActualizarClientes;

    private final ClienteDAO clienteDAO = new ClienteDaoImplMySQL();

    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    private final FilteredList<Cliente> clientesFiltrados = new FilteredList<>(listaClientes, cliente -> true);

    private final SortedList<Cliente> clientesOrdenados = new SortedList<>(clientesFiltrados);

    @FXML
    public void initialize() {

        configurarTabla();

        configurarBusqueda();

        configurarBotones();

        cargarClientes();

    }

    private void configurarTabla() {

        colRut.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));

        colNombre.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombre()));

        colTelefono.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTelefono()));

        tblClientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        clientesOrdenados.comparatorProperty().bind(tblClientes.comparatorProperty());

        tblClientes.setItems(clientesOrdenados);

        tblClientes.setPlaceholder(new Label("No se encontraron clientes."));

    }

    private void abrirFormularioCliente(Cliente cliente) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/sa_street_food/formulario-cliente-view.fxml"));

            Scene scene = new Scene(loader.load());

            FormularioClienteController controller = loader.getController();

            Stage stage = new Stage();

            if (cliente == null) {

                stage.setTitle("S&A Street Food - Nuevo cliente");

            } else {

                stage.setTitle("S&A Street Food - Modificar cliente");

                controller.cargarCliente(cliente);

            }

            stage.setScene(scene);

            stage.initOwner(btnNuevoCliente.getScene().getWindow());

            stage.initModality(Modality.WINDOW_MODAL);

            stage.setResizable(false);

            stage.showAndWait();

            cargarClientes();

        } catch (IOException e) {

            mostrarError("No se pudo abrir el formulario", e.getMessage());

            e.printStackTrace();

        }

    }

    private void modificarCliente() {

        Cliente clienteSeleccionado = tblClientes.getSelectionModel().getSelectedItem();

        if (clienteSeleccionado == null) {

            mostrarError("Cliente no seleccionado", "Debe seleccionar un cliente de la tabla.");

            return;

        }

        abrirFormularioCliente(clienteSeleccionado);

    }

    private void eliminarCliente() {

        Cliente clienteSeleccionado = tblClientes.getSelectionModel().getSelectedItem();

        if (clienteSeleccionado == null) {

            mostrarError("Cliente no seleccionado", "Debe seleccionar un cliente de la tabla.");

            return;

        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("S&A Street Food");

        confirmacion.setHeaderText("Confirmar eliminación");

        confirmacion.setContentText("¿Está seguro de eliminar al cliente " + clienteSeleccionado.getNombre() + "?\n\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {

            try {

                clienteDAO.eliminar(clienteSeleccionado.getIdCliente());

                mostrarInformacion("Cliente eliminado", "El cliente fue eliminado correctamente.");

                cargarClientes();

            } catch (PersistenciaException e) {

                mostrarError("No se pudo eliminar el cliente", e.getMessage());

            }

        }

    }

    private void mostrarInformacion(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    public void cargarClientes() {

        try {

            listaClientes.setAll(clienteDAO.listar());

            actualizarIndicadores();

        } catch (PersistenciaException e) {

            mostrarError("No se pudieron cargar los clientes", e.getMessage());

        }

    }

    private void actualizarIndicadores() {

        lblTotalClientes.setText(String.valueOf(listaClientes.size()));

    }

    private void mostrarError(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    private void configurarBusqueda() {

        txtBuscarCliente.textProperty().addListener((obs, anterior, nuevo) -> {

            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase(Locale.ROOT);

            clientesFiltrados.setPredicate(cliente -> {

                if (texto.isEmpty()) {
                    return true;
                }

                boolean coincideNombre = cliente.getNombre().toLowerCase(Locale.ROOT).contains(texto);

                boolean coincideRut = cliente.getRut().toLowerCase(Locale.ROOT).contains(texto);

                return coincideNombre || coincideRut;

            });

        });

    }

    private void configurarBotones() {

        btnNuevoCliente.setOnAction(event -> abrirFormularioCliente(null));

        btnModificarCliente.setOnAction(event -> modificarCliente());

        btnEliminarCliente.setOnAction(event -> eliminarCliente());

        btnActualizarClientes.setOnAction(event -> cargarClientes());

        btnModificarCliente.disableProperty().bind(tblClientes.getSelectionModel().selectedItemProperty().isNull());

        btnEliminarCliente.disableProperty().bind(tblClientes.getSelectionModel().selectedItemProperty().isNull());

    }

}
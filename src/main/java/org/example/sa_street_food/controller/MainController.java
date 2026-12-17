package org.example.sa_street_food.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.IOException;

import javafx.scene.control.Alert;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;

import org.example.sa_street_food.dao.PedidoDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.model.Pedido;
import org.example.sa_street_food.service.PedidoDaoImplMySQL;

import java.util.ArrayList;

public class MainController {

    @FXML
    private Button btnPedidos;

    @FXML
    private Button btnClientes;

    @FXML
    private Label lblTitulo;

    @FXML
    private Label lblSubtitulo;

    @FXML
    private Button btnNuevoPedido;

    @FXML
    private Label lblTotalPedidos;

    @FXML
    private Label lblRecibidos;

    @FXML
    private Label lblEnPreparacion;

    @FXML
    private Label lblListos;

    @FXML
    private Label lblEntregados;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cbxFiltroTipo;

    @FXML
    private TableView<Pedido> tblPedidos;

    @FXML
    private TableColumn<Pedido, String> colCodigo;

    @FXML
    private TableColumn<Pedido, String> colCliente;

    @FXML
    private TableColumn<Pedido, String> colTipo;

    @FXML
    private TableColumn<Pedido, Integer> colCantidad;

    @FXML
    private TableColumn<Pedido, String> colTotal;

    @FXML
    private TableColumn<Pedido, String> colEstado;

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnAvanzarEstado;

    @FXML
    private Button btnActualizar;

    private Node vistaPedidos;
    private Node vistaClientes;

    @FXML
    private BorderPane borderPrincipal;

    private final PedidoDAO pedidoDAO = new PedidoDaoImplMySQL();

    private final ObservableList<Pedido> listaPedidos = FXCollections.observableArrayList();

    private final FilteredList<Pedido> pedidosFiltrados = new FilteredList<>(listaPedidos, pedido -> true);

    @FXML
    public void initialize() {

        configurarTabla();

        configurarFiltro();

        configurarSeleccion();

        cargarPedidos();

        btnActualizar.setOnAction(event -> cargarPedidos());

        btnAvanzarEstado.setOnAction(event -> avanzarEstadoPedido());

        btnEliminar.setOnAction(event -> eliminarPedido());

        btnNuevoPedido.setOnAction(event -> abrirNuevoPedido());

        btnModificar.setOnAction(event -> modificarPedido());

        vistaPedidos = borderPrincipal.getCenter();

        btnPedidos.setOnAction(event -> mostrarPedidos());

        btnClientes.setOnAction(event -> mostrarClientes());

        actualizarMenu(true);
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodigo()));

        colCliente.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCliente().getNombre()));

        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTipo()));

        colCantidad.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCantidad()).asObject());

        colTotal.setCellValueFactory(cellData -> new SimpleStringProperty("$" + String.format(java.util.Locale.forLanguageTag("es-CL"), "%,d", cellData.getValue().calcularPrecio())));

        colEstado.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEstado()));

        tblPedidos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tblPedidos.setPlaceholder(new Label("No hay pedidos para mostrar"));

        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);

        pedidosOrdenados.comparatorProperty().bind(tblPedidos.comparatorProperty());

        tblPedidos.setItems(pedidosOrdenados);
    }

    private void configurarFiltro() {

        cbxFiltroTipo.getItems().addAll("Todos", "Hamburguesa", "Pizza", "Completo");

        cbxFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            aplicarFiltros();
        });

        cbxFiltroTipo.valueProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            aplicarFiltros();
        });
    }

    private void aplicarFiltros() {

        String busqueda = txtBuscar.getText().trim().toLowerCase();

        String tipoSeleccionado = cbxFiltroTipo.getValue();

        pedidosFiltrados.setPredicate(pedido -> {

            boolean coincideBusqueda = pedido.getCodigo().toLowerCase().contains(busqueda)

                    || pedido.getCliente().getNombre().toLowerCase().contains(busqueda);

            boolean coincideTipo = tipoSeleccionado == null

                    || tipoSeleccionado.equals("Todos")

                    || pedido.getTipo().equalsIgnoreCase(tipoSeleccionado);

            return coincideBusqueda && coincideTipo;
        });
    }

    private void cargarPedidos() {

        try {

            ArrayList<Pedido> pedidos = pedidoDAO.listar();

            listaPedidos.setAll(pedidos);

            actualizarIndicadores();

        } catch (PersistenciaException e) {

            mostrarAlerta(Alert.AlertType.ERROR, "Error de persistencia", "No se pudieron cargar los pedidos.\n" + e.getMessage());
        }
    }

    private void actualizarIndicadores() {

        int recibidos = 0;
        int enPreparacion = 0;
        int listos = 0;
        int entregados = 0;

        for (Pedido pedido : listaPedidos) {

            switch (pedido.getEstado()) {

                case "RECIBIDO":
                    recibidos++;
                    break;

                case "EN_PREPARACION":
                    enPreparacion++;
                    break;

                case "LISTO":
                    listos++;
                    break;

                case "ENTREGADO":
                    entregados++;
                    break;
            }
        }

        lblTotalPedidos.setText(String.valueOf(listaPedidos.size()));

        lblRecibidos.setText(String.valueOf(recibidos));

        lblEnPreparacion.setText(String.valueOf(enPreparacion));

        lblListos.setText(String.valueOf(listos));

        lblEntregados.setText(String.valueOf(entregados));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void actualizarBotones() {

        Pedido seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        boolean habilitado = seleccionado != null && seleccionado.esModificable();

        btnModificar.setDisable(!habilitado);

        btnEliminar.setDisable(!habilitado);

        btnAvanzarEstado.setDisable(!habilitado);
    }

    private void configurarSeleccion() {

        tblPedidos.getSelectionModel().selectedItemProperty().addListener((observable, anterior, seleccionado) -> {
            actualizarBotones();
        });

        actualizarBotones();
    }

    private void avanzarEstadoPedido() {

        Pedido seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        try {

            pedidoDAO.avanzarEstado(seleccionado.getIdPedido());

            cargarPedidos();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado", "El estado del pedido se actualizó correctamente.");

        } catch (PersistenciaException e) {

            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void eliminarPedido() {

        Pedido seleccionado = tblPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        if (!seleccionado.esModificable()) {

            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida", "No se puede eliminar un pedido entregado.");

            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");

        confirmacion.setHeaderText("¿Deseas eliminar este pedido?");

        confirmacion.setContentText("Código: " + seleccionado.getCodigo() + "\nCliente: " + seleccionado.getCliente().getNombre() + "\n\nEsta acción no se puede deshacer.");

        ButtonType btnConfirmar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);

        confirmacion.getButtonTypes().setAll(btnConfirmar, ButtonType.CANCEL);

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == btnConfirmar) {

            try {

                pedidoDAO.eliminar(seleccionado.getIdPedido());

                cargarPedidos();

                mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido eliminado", "El pedido fue eliminado correctamente.");

            } catch (PersistenciaException e) {

                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirNuevoPedido() {

        abrirFormularioPedido(null);

    }

    private void abrirFormularioPedido(Pedido pedido) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/sa_street_food/pedido-view.fxml"));

            Scene scene = new Scene(loader.load());

            PedidoController controller = loader.getController();

            if (pedido != null) {

                controller.cargarPedido(pedido);

            }

            Stage stage = new Stage();

            if (pedido == null) {

                stage.setTitle("S&A Street Food - Nuevo pedido");

            } else {

                stage.setTitle("S&A Street Food - Modificar pedido");

            }

            stage.setScene(scene);

            stage.initOwner(btnNuevoPedido.getScene().getWindow());

            stage.initModality(Modality.WINDOW_MODAL);

            stage.setMinWidth(550);
            stage.setMinHeight(600);
            stage.setResizable(true);

            stage.showAndWait();

            cargarPedidos();

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Error");

            alerta.setHeaderText("No se pudo abrir el formulario");

            alerta.setContentText(e.getMessage());

            alerta.showAndWait();

            e.printStackTrace();

        }

    }

    private void modificarPedido() {

        Pedido pedido = tblPedidos.getSelectionModel().getSelectedItem();

        if (pedido == null) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("S&A Street Food");

            alerta.setHeaderText("Ningún pedido seleccionado");

            alerta.setContentText("Debe seleccionar un pedido de la tabla.");

            alerta.showAndWait();

            return;

        }

        if (!pedido.esModificable()) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("S&A Street Food");

            alerta.setHeaderText("Pedido no modificable");

            alerta.setContentText("No se puede modificar un pedido entregado.");

            alerta.showAndWait();

            return;

        }

        abrirFormularioPedido(pedido);

    }

    private void mostrarClientes() {

        try {

            if (vistaClientes == null) {

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/sa_street_food/gestion-clientes-view.fxml"));

                vistaClientes = loader.load();

            }

            borderPrincipal.setCenter(vistaClientes);

            actualizarMenu(false);

        } catch (IOException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("S&A Street Food");

            alerta.setHeaderText("No se pudo cargar el módulo de clientes");

            alerta.setContentText(e.getMessage());

            alerta.showAndWait();

            e.printStackTrace();

        }

    }

    private void mostrarPedidos() {

        borderPrincipal.setCenter(vistaPedidos);

        actualizarMenu(true);

        cargarPedidos();

    }

    private void actualizarMenu(boolean pedidosActivo) {

        String estiloActivo = "-fx-background-color: #F59E0B;" + "-fx-text-fill: #20252D;" + "-fx-font-weight: bold;" + "-fx-background-radius: 5;" + "-fx-cursor: hand;";

        String estiloInactivo = "-fx-background-color: transparent;" + "-fx-text-fill: white;" + "-fx-font-weight: bold;" + "-fx-background-radius: 5;" + "-fx-cursor: hand;";

        if (pedidosActivo) {

            btnPedidos.setStyle(estiloActivo);
            btnClientes.setStyle(estiloInactivo);

        } else {

            btnPedidos.setStyle(estiloInactivo);
            btnClientes.setStyle(estiloActivo);

        }

    }
}
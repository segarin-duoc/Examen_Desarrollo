package org.example.sa_street_food.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.sa_street_food.model.Cliente;
import javafx.stage.Stage;
import org.example.sa_street_food.dao.ClienteDAO;
import org.example.sa_street_food.dao.PedidoDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;
import org.example.sa_street_food.service.PedidoDaoImplMySQL;
import org.example.sa_street_food.model.Pedido;
import javafx.util.StringConverter;
import org.example.sa_street_food.model.Hamburguesa;
import org.example.sa_street_food.model.Pizza;
import org.example.sa_street_food.model.Completo;
import org.example.sa_street_food.model.IPreparable;

import java.time.LocalDateTime;

import java.text.NumberFormat;
import java.util.Locale;

public class PedidoController {

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSubtitulo;

    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<Cliente> cbxCliente;
    @FXML
    private ComboBox<String> cbxTipoPedido;
    @FXML
    private ComboBox<String> cbxModalidad;
    @FXML
    private Spinner<Integer> spnCantidad;
    @FXML
    private TextField txtEstado;

    @FXML
    private VBox pnlHamburguesa;
    @FXML
    private Spinner<Integer> spnCantidadCarnes;
    @FXML
    private CheckBox chkCombo;

    @FXML
    private VBox pnlPizza;
    @FXML
    private ComboBox<String> cbxTamanoPizza;
    @FXML
    private Spinner<Integer> spnIngredientesExtra;

    @FXML
    private VBox pnlCompleto;
    @FXML
    private ComboBox<String> cbxVariedadCompleto;
    @FXML
    private ComboBox<String> cbxTamanoCompleto;

    @FXML
    private Label lblPrecioTotal;
    @FXML
    private Label lblTiempoPreparacion;

    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private final ClienteDAO clienteDAO = new ClienteDaoImplMySQL();
    private final PedidoDAO pedidoDAO = new PedidoDaoImplMySQL();
    private Pedido pedidoOriginal;

    @FXML
    public void initialize() {

        configurarComboBox();
        configurarSpinner();
        configurarPaneles();

        configurarComboBoxCliente();
        cargarClientes();
        generarCodigoPedido();

        configurarEventosCalculo();
        actualizarResumen();

        btnCancelar.setOnAction(event -> cerrarFormulario());

        btnGuardar.setOnAction(event -> guardarPedido());

    }

    private void cargarClientes() {

        try {

            cbxCliente.getItems().setAll(clienteDAO.listar());

        } catch (PersistenciaException e) {

            mostrarError("No se pudieron cargar los clientes", e.getMessage());

        }

    }

    private void configurarComboBoxCliente() {

        cbxCliente.setConverter(new StringConverter<Cliente>() {

            @Override
            public String toString(Cliente cliente) {

                if (cliente == null) {
                    return "";
                }

                return cliente.getNombre();

            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }

        });

    }

    private void generarCodigoPedido() {

        try {

            int mayorNumero = 0;

            for (Pedido pedido : pedidoDAO.listar()) {

                String codigo = pedido.getCodigo();

                int numero = Integer.parseInt(codigo.substring(4));

                if (numero > mayorNumero) {
                    mayorNumero = numero;
                }

            }

            if (mayorNumero >= 9999) {
                throw new IllegalStateException("Se alcanzó el límite de códigos disponibles.");
            }

            String nuevoCodigo = String.format("PED-%04d", mayorNumero + 1);

            txtCodigo.setText(nuevoCodigo);

        } catch (PersistenciaException | IllegalStateException | NumberFormatException e) {

            txtCodigo.clear();

            mostrarError("No se pudo generar el código", e.getMessage());

        }

    }

    public void cargarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException("Debe seleccionar un pedido.");
        }

        if (!pedido.esModificable()) {
            throw new IllegalStateException("No se puede modificar un pedido entregado.");
        }

        this.pedidoOriginal = pedido;


        lblTitulo.setText("Modificar Pedido");

        lblSubtitulo.setText("Actualiza los datos del pedido seleccionado.");

        btnGuardar.setText("Guardar cambios");


        txtCodigo.setText(pedido.getCodigo());

        txtEstado.setText(pedido.getEstado());

        cbxModalidad.setValue(pedido.getModalidad());

        spnCantidad.getValueFactory().setValue(pedido.getCantidad());


        for (Cliente cliente : cbxCliente.getItems()) {

            if (cliente.getIdCliente() == pedido.getCliente().getIdCliente()) {

                cbxCliente.setValue(cliente);

                break;

            }

        }


        if (pedido instanceof Hamburguesa hamburguesa) {

            cbxTipoPedido.setValue("Hamburguesa");

            spnCantidadCarnes.getValueFactory().setValue(hamburguesa.getCantidadCarnes());

            chkCombo.setSelected(hamburguesa.isCombo());

        } else if (pedido instanceof Pizza pizza) {

            cbxTipoPedido.setValue("Pizza");

            cbxTamanoPizza.setValue(pizza.getTamano());

            spnIngredientesExtra.getValueFactory().setValue(pizza.getIngredientesExtra());

        } else if (pedido instanceof Completo completo) {

            cbxTipoPedido.setValue("Completo");

            cbxVariedadCompleto.setValue(completo.getVariedad());

            cbxTamanoCompleto.setValue(completo.getTamano());

        }

        cbxTipoPedido.setDisable(true);

        actualizarResumen();

    }

    private void mostrarError(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    private Pedido construirPedidoTemporal() {

        String tipo = cbxTipoPedido.getValue();

        if (tipo == null) {
            return null;
        }

        Pedido pedido;

        switch (tipo) {

            case "Hamburguesa":

                Hamburguesa hamburguesa = new Hamburguesa();

                hamburguesa.setCantidadCarnes(spnCantidadCarnes.getValue());

                hamburguesa.setCombo(chkCombo.isSelected());

                pedido = hamburguesa;

                break;

            case "Pizza":

                if (cbxTamanoPizza.getValue() == null) {
                    return null;
                }

                Pizza pizza = new Pizza();

                pizza.setTamano(cbxTamanoPizza.getValue());

                pizza.setIngredientesExtra(spnIngredientesExtra.getValue());

                pedido = pizza;

                break;

            case "Completo":

                if (cbxVariedadCompleto.getValue() == null || cbxTamanoCompleto.getValue() == null) {
                    return null;
                }

                Completo completo = new Completo();

                completo.setVariedad(cbxVariedadCompleto.getValue());

                completo.setTamano(cbxTamanoCompleto.getValue());

                pedido = completo;

                break;

            default:

                return null;

        }

        pedido.setCantidad(spnCantidad.getValue());

        return pedido;

    }

    private void actualizarResumen() {

        Pedido pedido = construirPedidoTemporal();

        if (pedido == null) {

            lblPrecioTotal.setText("$0");
            lblTiempoPreparacion.setText("0 min");

            return;

        }

        int precio = pedido.calcularPrecio();

        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

        formato.setMaximumFractionDigits(0);

        lblPrecioTotal.setText(formato.format(precio));

        if (pedido instanceof IPreparable preparable) {

            int tiempo = preparable.calcularTiempoPreparacion();

            lblTiempoPreparacion.setText(tiempo + " min");

        }

    }

    private Pedido construirPedido() {

        validarFormulario();

        Pedido pedido = construirPedidoTemporal();

        if (pedido == null) {
            throw new IllegalArgumentException("No se pudo construir el pedido.");
        }

        pedido.setCodigo(txtCodigo.getText());

        pedido.setCliente(cbxCliente.getValue());

        pedido.setModalidad(cbxModalidad.getValue());

        if (pedidoOriginal == null) {


            pedido.setFecha(LocalDateTime.now());

        } else {


            pedido.setIdPedido(pedidoOriginal.getIdPedido());

            pedido.setFecha(pedidoOriginal.getFecha());


            while (!pedido.getEstado().equals(pedidoOriginal.getEstado())) {

                pedido.avanzarEstado();

            }

        }

        return pedido;

    }

    private void guardarPedido() {

        try {

            Pedido pedido = construirPedido();

            if (pedidoOriginal == null) {


                pedidoDAO.agregar(pedido);

                mostrarInformacion("Pedido registrado", "El pedido " + pedido.getCodigo() + " fue registrado correctamente.");

            } else {


                if (!pedidoOriginal.esModificable()) {

                    throw new IllegalStateException("No se puede modificar un pedido entregado.");

                }

                pedidoDAO.modificar(pedido);

                mostrarInformacion("Pedido modificado", "El pedido " + pedido.getCodigo() + " fue actualizado correctamente.");

            }

            cerrarFormulario();

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarAdvertencia("Datos incompletos o incorrectos", e.getMessage());

        } catch (PersistenciaException e) {

            mostrarError("No se pudo guardar el pedido", e.getMessage());

        }

    }

    private void mostrarInformacion(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    private void mostrarAdvertencia(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    private void configurarEventosCalculo() {


        cbxTipoPedido.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

        spnCantidad.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());


        spnCantidadCarnes.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

        chkCombo.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());


        cbxTamanoPizza.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

        spnIngredientesExtra.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());


        cbxVariedadCompleto.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

        cbxTamanoCompleto.valueProperty().addListener((obs, anterior, nuevo) -> actualizarResumen());

    }

    private void validarFormulario() {

        if (txtCodigo.getText().isBlank()) {
            throw new IllegalArgumentException("No se ha generado el código del pedido.");
        }

        if (cbxCliente.getValue() == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        if (cbxTipoPedido.getValue() == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de pedido.");
        }

        if (cbxModalidad.getValue() == null) {
            throw new IllegalArgumentException("Debe seleccionar una modalidad.");
        }

        switch (cbxTipoPedido.getValue()) {

            case "Pizza":

                if (cbxTamanoPizza.getValue() == null) {
                    throw new IllegalArgumentException("Debe seleccionar el tamaño de la pizza.");
                }

                break;

            case "Completo":

                if (cbxVariedadCompleto.getValue() == null) {
                    throw new IllegalArgumentException("Debe seleccionar la variedad del completo.");
                }

                if (cbxTamanoCompleto.getValue() == null) {
                    throw new IllegalArgumentException("Debe seleccionar el tamaño del completo.");
                }

                break;

        }

    }

    private void configurarComboBox() {

        cbxTipoPedido.getItems().addAll("Hamburguesa", "Pizza", "Completo");

        cbxModalidad.getItems().addAll("LOCAL", "RETIRO");

        cbxTamanoPizza.getItems().addAll("INDIVIDUAL", "MEDIANA", "FAMILIAR");

        cbxVariedadCompleto.getItems().addAll("ITALIANO", "DINAMICO", "AS");

        cbxTamanoCompleto.getItems().addAll("NORMAL", "XL");

    }

    private void configurarSpinner() {

        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        spnCantidadCarnes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 1));

        spnIngredientesExtra.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

    }

    private void configurarPaneles() {

        pnlHamburguesa.visibleProperty().bind(cbxTipoPedido.valueProperty().isEqualTo("Hamburguesa"));

        pnlHamburguesa.managedProperty().bind(pnlHamburguesa.visibleProperty());

        pnlPizza.visibleProperty().bind(cbxTipoPedido.valueProperty().isEqualTo("Pizza"));

        pnlPizza.managedProperty().bind(pnlPizza.visibleProperty());

        pnlCompleto.visibleProperty().bind(cbxTipoPedido.valueProperty().isEqualTo("Completo"));

        pnlCompleto.managedProperty().bind(pnlCompleto.visibleProperty());

    }

    private void cerrarFormulario() {

        Stage stage = (Stage) btnCancelar.getScene().getWindow();

        stage.close();

    }

}

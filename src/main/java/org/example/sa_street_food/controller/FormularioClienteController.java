package org.example.sa_street_food.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.sa_street_food.model.Cliente;
import org.example.sa_street_food.dao.ClienteDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;

import java.util.Locale;

public class FormularioClienteController {


    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSubtitulo;


    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;


    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private final ClienteDAO clienteDAO = new ClienteDaoImplMySQL();
    private Cliente clienteEdicion;

    @FXML
    public void initialize() {

        btnCancelar.setOnAction(event -> cerrarFormulario());

        btnGuardar.setOnAction(event -> guardarCliente());

    }

    private void cerrarFormulario() {

        Stage stage = (Stage) btnCancelar.getScene().getWindow();

        stage.close();

    }

    private void validarCampos() {

        String rut = txtRut.getText().trim().toUpperCase(Locale.ROOT);

        String nombre = txtNombre.getText().trim();

        String telefono = txtTelefono.getText().trim();

        if (rut.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el RUT del cliente.");
        }

        if (!rut.matches("[0-9]{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT debe ingresarse sin puntos y con guion.");
        }

        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el nombre del cliente.");
        }

        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar los 100 caracteres.");
        }

        if (!telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos.");
        }

    }

    private void guardarCliente() {

        try {

            validarCampos();

            String rut = txtRut.getText().trim().toUpperCase(Locale.ROOT);

            String nombre = txtNombre.getText().trim();

            String telefono = txtTelefono.getText().trim();

            if (clienteEdicion == null) {

                // MODO REGISTRO

                Cliente clienteExistente = clienteDAO.buscarPorRut(rut);

                if (clienteExistente != null) {

                    throw new IllegalArgumentException("Ya existe un cliente registrado con ese RUT.");

                }

                Cliente cliente = new Cliente();

                cliente.setRut(rut);
                cliente.setNombre(nombre);
                cliente.setTelefono(telefono);

                clienteDAO.agregar(cliente);

                mostrarInformacion("Cliente registrado", "El cliente fue registrado correctamente.");

            } else {

                // MODO MODIFICACION

                Cliente cliente = new Cliente();

                cliente.setIdCliente(clienteEdicion.getIdCliente());

                cliente.setRut(clienteEdicion.getRut());
                cliente.setNombre(nombre);
                cliente.setTelefono(telefono);

                clienteDAO.modificar(cliente);

                mostrarInformacion("Cliente modificado", "Los datos fueron actualizados correctamente.");

            }

            cerrarFormulario();

        } catch (IllegalArgumentException e) {

            mostrarError("Datos incorrectos", e.getMessage());

        } catch (PersistenciaException e) {

            mostrarError("Error de persistencia", e.getMessage());

        }

    }

    public void cargarCliente(Cliente cliente) {

        this.clienteEdicion = cliente;

        lblTitulo.setText("Modificar Cliente");

        lblSubtitulo.setText("Actualiza los datos del cliente seleccionado.");

        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());

        txtRut.setEditable(false);

        btnGuardar.setText("Guardar cambios");

    }

    private void mostrarInformacion(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

    private void mostrarError(String encabezado, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("S&A Street Food");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);

        alerta.showAndWait();

    }

}
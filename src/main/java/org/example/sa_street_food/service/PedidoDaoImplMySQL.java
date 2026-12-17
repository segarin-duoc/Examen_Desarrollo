package org.example.sa_street_food.service;

import org.example.sa_street_food.conexion.ConexionBD;
import org.example.sa_street_food.dao.PedidoDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class PedidoDaoImplMySQL implements PedidoDAO {

    private static final String SQL_SELECT = "SELECT p.id_pedido, p.codigo, p.fecha, " + "p.cantidad, p.modalidad, p.estado, p.tipo, " + "c.id_cliente, c.rut, c.nombre, c.telefono, " + "h.cantidad_carnes, h.combo, " + "pi.tamano AS tamano_pizza, " + "pi.ingredientes_extra, " + "co.variedad, co.tamano AS tamano_completo " + "FROM pedido p " + "INNER JOIN cliente c " + "ON p.id_cliente = c.id_cliente " + "LEFT JOIN hamburguesa h " + "ON p.id_pedido = h.id_pedido " + "LEFT JOIN pizza pi " + "ON p.id_pedido = pi.id_pedido " + "LEFT JOIN completo co " + "ON p.id_pedido = co.id_pedido";

    @Override
    public void agregar(Pedido pedido) throws PersistenciaException {

        if (!"RECIBIDO".equals(pedido.getEstado())) {
            throw new PersistenciaException("Un pedido nuevo debe estar en estado RECIBIDO.");
        }

        String sql = "INSERT INTO pedido " + "(id_cliente, codigo, fecha, cantidad, " + "modalidad, estado, tipo) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.conectar()) {

            conn.setAutoCommit(false);

            try {

                int idPedido;

                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, pedido.getCliente().getIdCliente());
                    ps.setString(2, pedido.getCodigo());
                    ps.setObject(3, pedido.getFecha());
                    ps.setInt(4, pedido.getCantidad());
                    ps.setString(5, pedido.getModalidad());
                    ps.setString(6, pedido.getEstado());
                    ps.setString(7, pedido.getTipo());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            idPedido = rs.getInt(1);
                        } else {
                            throw new SQLException("No se pudo recuperar el ID del pedido.");
                        }
                    }
                }

                insertarDetalle(conn, pedido, idPedido);

                conn.commit();

                pedido.setIdPedido(idPedido);

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new PersistenciaException("Error al registrar el pedido.", e);
        }
    }

    private void insertarDetalle(Connection conn, Pedido pedido, int idPedido) throws SQLException {

        switch (pedido.getTipo()) {

            case "HAMBURGUESA":

                Hamburguesa hamburguesa = (Hamburguesa) pedido;

                String sqlHamburguesa = "INSERT INTO hamburguesa " + "(id_pedido, cantidad_carnes, combo) " + "VALUES (?, ?, ?)";

                try (PreparedStatement ps = conn.prepareStatement(sqlHamburguesa)) {

                    ps.setInt(1, idPedido);
                    ps.setInt(2, hamburguesa.getCantidadCarnes());
                    ps.setBoolean(3, hamburguesa.isCombo());

                    ps.executeUpdate();
                }

                break;

            case "PIZZA":

                Pizza pizza = (Pizza) pedido;

                String sqlPizza = "INSERT INTO pizza " + "(id_pedido, tamano, ingredientes_extra) " + "VALUES (?, ?, ?)";

                try (PreparedStatement ps = conn.prepareStatement(sqlPizza)) {

                    ps.setInt(1, idPedido);
                    ps.setString(2, pizza.getTamano());
                    ps.setInt(3, pizza.getIngredientesExtra());

                    ps.executeUpdate();
                }

                break;

            case "COMPLETO":

                Completo completo = (Completo) pedido;

                String sqlCompleto = "INSERT INTO completo " + "(id_pedido, variedad, tamano) " + "VALUES (?, ?, ?)";

                try (PreparedStatement ps = conn.prepareStatement(sqlCompleto)) {

                    ps.setInt(1, idPedido);
                    ps.setString(2, completo.getVariedad());
                    ps.setString(3, completo.getTamano());

                    ps.executeUpdate();
                }

                break;

            default:

                throw new SQLException("Tipo de pedido no reconocido.");
        }
    }

    @Override
    public ArrayList<Pedido> listar() throws PersistenciaException {

        ArrayList<Pedido> pedidos = new ArrayList<>();

        String sql = SQL_SELECT + " ORDER BY p.id_pedido";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pedido pedido = reconstruirPedido(rs);

                pedidos.add(pedido);
            }

        } catch (SQLException | IllegalArgumentException e) {

            throw new PersistenciaException("Error al listar los pedidos.", e);
        }

        return pedidos;
    }

    @Override
    public Pedido buscarPorCodigo(String codigo) throws PersistenciaException {

        String sql = SQL_SELECT + " WHERE p.codigo = ?";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return reconstruirPedido(rs);
                }
            }

        } catch (SQLException | IllegalArgumentException e) {

            throw new PersistenciaException("Error al buscar el pedido.", e);
        }

        return null;
    }

    @Override
    public void modificar(Pedido pedido) throws PersistenciaException {

        if (!pedido.esModificable()) {
            throw new PersistenciaException("No se puede modificar un pedido entregado.");
        }

        String sql = "UPDATE pedido " + "SET id_cliente = ?, cantidad = ?, modalidad = ? " + "WHERE id_pedido = ? " + "AND tipo = ? " + "AND estado <> 'ENTREGADO'";

        try (Connection conn = ConexionBD.conectar()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, pedido.getCliente().getIdCliente());
                    ps.setInt(2, pedido.getCantidad());
                    ps.setString(3, pedido.getModalidad());
                    ps.setInt(4, pedido.getIdPedido());
                    ps.setString(5, pedido.getTipo());

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        throw new SQLException("El pedido no existe, está entregado " + "o su tipo no coincide.");
                    }
                }

                modificarDetalle(conn, pedido);

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new PersistenciaException("Error al modificar el pedido: " + e.getMessage(), e);
        }
    }

    private void modificarDetalle(Connection conn, Pedido pedido) throws SQLException {

        switch (pedido.getTipo()) {

            case "HAMBURGUESA":

                Hamburguesa hamburguesa = (Hamburguesa) pedido;

                String sqlHamburguesa = "UPDATE hamburguesa " + "SET cantidad_carnes = ?, combo = ? " + "WHERE id_pedido = ?";

                try (PreparedStatement ps = conn.prepareStatement(sqlHamburguesa)) {

                    ps.setInt(1, hamburguesa.getCantidadCarnes());
                    ps.setBoolean(2, hamburguesa.isCombo());
                    ps.setInt(3, pedido.getIdPedido());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No se encontró el detalle de hamburguesa.");
                    }
                }

                break;

            case "PIZZA":

                Pizza pizza = (Pizza) pedido;

                String sqlPizza = "UPDATE pizza " + "SET tamano = ?, ingredientes_extra = ? " + "WHERE id_pedido = ?";

                try (PreparedStatement ps = conn.prepareStatement(sqlPizza)) {

                    ps.setString(1, pizza.getTamano());
                    ps.setInt(2, pizza.getIngredientesExtra());
                    ps.setInt(3, pedido.getIdPedido());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No se encontró el detalle de pizza.");
                    }
                }

                break;

            case "COMPLETO":

                Completo completo = (Completo) pedido;

                String sqlCompleto = "UPDATE completo " + "SET variedad = ?, tamano = ? " + "WHERE id_pedido = ?";

                try (PreparedStatement ps = conn.prepareStatement(sqlCompleto)) {

                    ps.setString(1, completo.getVariedad());
                    ps.setString(2, completo.getTamano());
                    ps.setInt(3, pedido.getIdPedido());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No se encontró el detalle de completo.");
                    }
                }

                break;

            default:

                throw new SQLException("Tipo de pedido no reconocido.");
        }
    }

    @Override
    public void eliminar(int idPedido) throws PersistenciaException {

        String sql = "DELETE FROM pedido " + "WHERE id_pedido = ? " + "AND estado <> 'ENTREGADO'";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("El pedido no existe o ya fue entregado.");
            }

        } catch (SQLException e) {

            throw new PersistenciaException("Error al eliminar el pedido.", e);
        }
    }

    @Override
    public void avanzarEstado(int idPedido) throws PersistenciaException {

        String sql = "UPDATE pedido " + "SET estado = CASE estado " + "WHEN 'RECIBIDO' THEN 'EN_PREPARACION' " + "WHEN 'EN_PREPARACION' THEN 'LISTO' " + "WHEN 'LISTO' THEN 'ENTREGADO' " + "ELSE estado END " + "WHERE id_pedido = ? " + "AND estado <> 'ENTREGADO'";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("El pedido no existe o ya fue entregado.");
            }

        } catch (SQLException e) {

            throw new PersistenciaException("Error al avanzar el estado del pedido.", e);
        }
    }

    private void recuperarEstado(Pedido pedido, String estado) throws SQLException {

        switch (estado) {

            case "RECIBIDO":
                break;

            case "EN_PREPARACION":
                pedido.avanzarEstado();
                break;

            case "LISTO":
                pedido.avanzarEstado();
                pedido.avanzarEstado();
                break;

            case "ENTREGADO":
                pedido.avanzarEstado();
                pedido.avanzarEstado();
                pedido.avanzarEstado();
                break;

            default:
                throw new SQLException("Estado del pedido no reconocido.");
        }
    }

    private Pedido reconstruirPedido(ResultSet rs) throws SQLException {

        Cliente cliente = new Cliente();

        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setRut(rs.getString("rut"));
        cliente.setNombre(rs.getString("nombre"));
        cliente.setTelefono(rs.getString("telefono"));

        int idPedido = rs.getInt("id_pedido");
        String codigo = rs.getString("codigo");

        LocalDateTime fecha = rs.getObject("fecha", LocalDateTime.class);

        int cantidad = rs.getInt("cantidad");
        String modalidad = rs.getString("modalidad");
        String tipo = rs.getString("tipo");
        String estado = rs.getString("estado");

        Pedido pedido;

        switch (tipo) {

            case "HAMBURGUESA":

                pedido = new Hamburguesa(idPedido, codigo, fecha, cantidad, modalidad, cliente, rs.getInt("cantidad_carnes"), rs.getBoolean("combo"));

                break;

            case "PIZZA":

                pedido = new Pizza(idPedido, codigo, fecha, cantidad, modalidad, cliente, rs.getString("tamano_pizza"), rs.getInt("ingredientes_extra"));

                break;

            case "COMPLETO":

                pedido = new Completo(idPedido, codigo, fecha, cantidad, modalidad, cliente, rs.getString("variedad"), rs.getString("tamano_completo"));

                break;

            default:

                throw new SQLException("Tipo de pedido no reconocido.");
        }

        recuperarEstado(pedido, estado);

        return pedido;
    }
}

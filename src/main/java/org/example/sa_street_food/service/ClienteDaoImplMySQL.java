package org.example.sa_street_food.service;

import org.example.sa_street_food.conexion.ConexionBD;
import org.example.sa_street_food.dao.ClienteDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.model.Cliente;


import java.sql.*;
import java.util.ArrayList;

public class ClienteDaoImplMySQL implements ClienteDAO {

    @Override
    public void agregar(Cliente cliente) throws PersistenciaException {

        String sql = "INSERT INTO cliente (rut, nombre, telefono) " + "VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setIdCliente(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al agregar el cliente.", e);
        }
    }

    @Override
    public ArrayList<Cliente> listar() throws PersistenciaException {

        ArrayList<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM cliente ORDER BY nombre";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente();

                cliente.setIdCliente(rs.getInt("id_cliente"));
                cliente.setRut(rs.getString("rut"));
                cliente.setNombre(rs.getString("nombre"));
                cliente.setTelefono(rs.getString("telefono"));

                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes.", e);
        }

        return clientes;
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {

        String sql = "SELECT * FROM cliente WHERE rut = ?";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Cliente cliente = new Cliente();

                    cliente.setIdCliente(rs.getInt("id_cliente"));
                    cliente.setRut(rs.getString("rut"));
                    cliente.setNombre(rs.getString("nombre"));
                    cliente.setTelefono(rs.getString("telefono"));

                    return cliente;
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente.", e);
        }

        return null;
    }

    @Override
    public void modificar(Cliente cliente) throws PersistenciaException {

        String sql = "UPDATE cliente SET rut = ?, nombre = ?, telefono = ? WHERE id_cliente = ?";

        try (Connection conn = ConexionBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getIdCliente());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al modificar el cliente.", e);
        }
    }

    @Override
    public void eliminar(int idCliente) throws PersistenciaException {

        String sqlValidar = """
                SELECT COUNT(*)
                FROM pedido
                WHERE id_cliente = ?
                """;

        String sqlEliminar = """
                DELETE FROM cliente
                WHERE id_cliente = ?
                """;

        try (Connection conexion = ConexionBD.conectar()) {

            try (PreparedStatement ps = conexion.prepareStatement(sqlValidar)) {

                ps.setInt(1, idCliente);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        throw new PersistenciaException("No se puede eliminar el cliente " + "porque tiene pedidos asociados.");

                    }

                }

            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlEliminar)) {

                ps.setInt(1, idCliente);

                int filasAfectadas = ps.executeUpdate();

                if (filasAfectadas == 0) {

                    throw new PersistenciaException("No se encontró el cliente que desea eliminar.");

                }

            }

        } catch (SQLException e) {

            throw new PersistenciaException("Error al eliminar el cliente.", e);

        }

    }
}

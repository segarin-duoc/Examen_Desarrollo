package org.example.sa_street_food.Test;

import org.example.sa_street_food.dao.*;
import org.example.sa_street_food.model.*;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;
import org.example.sa_street_food.service.PedidoDaoImplMySQL;

public class TestPedidoDAO {

    public static void main(String[] args) {

        PedidoDAO dao = new PedidoDaoImplMySQL();
        ClienteDAO clienteDAO = new ClienteDaoImplMySQL();

        try {

            Cliente cliente = clienteDAO.buscarPorRut("11111111-1");

            if (cliente == null) {
                System.out.println("Cliente no encontrado.");
                return;
            }

            Pizza pizza = new Pizza(0, "PED-0099", java.time.LocalDateTime.now(), 1, "RETIRO", cliente, "MEDIANA", 2);

            dao.agregar(pizza);

            System.out.println("Pedido creado: " + pizza.getCodigo());

            dao.eliminar(pizza.getIdPedido());

            Pedido eliminado = dao.buscarPorCodigo("PED-0099");

            if (eliminado == null) {
                System.out.println("Pedido eliminado correctamente.");
            }

        } catch (PersistenciaException e) {

            System.out.println(e.getMessage());
        }
    }
}
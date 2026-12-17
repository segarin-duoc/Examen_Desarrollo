package org.example.sa_street_food.Test;

import org.example.sa_street_food.dao.*;
import org.example.sa_street_food.model.*;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;
import org.example.sa_street_food.service.PedidoDaoImplMySQL;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class TestPersistencia {

    private static final ClienteDAO clienteDAO = new ClienteDaoImplMySQL();

    private static final PedidoDAO pedidoDAO = new PedidoDaoImplMySQL();

    public static void main(String[] args) {

        try {

            Cliente cliente = probarClientes();

            probarRegistro(cliente);

            probarListado();

            probarBusqueda();

            probarModificacion();

            probarCodigoDuplicado(cliente);

            probarAvanceEstado();

            probarRestricciones();

            probarEliminacion();

            System.out.println("\n==========================");
            System.out.println("PRUEBAS FINALIZADAS");
            System.out.println("==========================");

        } catch (PersistenciaException e) {

            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // PRUEBA 1: CLIENTES

    private static Cliente probarClientes() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 1: CLIENTES ---");

        ArrayList<Cliente> clientes = clienteDAO.listar();

        System.out.println("Total clientes: " + clientes.size());

        if (clientes.isEmpty()) {
            throw new PersistenciaException("No existen clientes para realizar las pruebas.");
        }

        Cliente cliente = clientes.get(0);

        System.out.println("Cliente seleccionado: " + cliente.getNombre());

        return cliente;
    }

    // PRUEBAS 2, 3 Y 4: REGISTRO

    private static void probarRegistro(Cliente cliente) throws PersistenciaException {

        System.out.println("\n--- PRUEBAS 2, 3 Y 4: REGISTRO ---");

        Hamburguesa hamburguesa = new Hamburguesa(0, "PED-0901", LocalDateTime.now(), 2, "LOCAL", cliente, 2, true);

        Pizza pizza = new Pizza(0, "PED-0902", LocalDateTime.now(), 1, "RETIRO", cliente, "FAMILIAR", 3);

        Completo completo = new Completo(0, "PED-0903", LocalDateTime.now(), 3, "LOCAL", cliente, "ITALIANO", "XL");

        pedidoDAO.agregar(hamburguesa);
        pedidoDAO.agregar(pizza);
        pedidoDAO.agregar(completo);

        System.out.println("Hamburguesa registrada. ID: " + hamburguesa.getIdPedido());

        System.out.println("Pizza registrada. ID: " + pizza.getIdPedido());

        System.out.println("Completo registrado. ID: " + completo.getIdPedido());
    }

    // PRUEBA 5: LISTADO

    private static void probarListado() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 5: LISTADO ---");

        ArrayList<Pedido> pedidos = pedidoDAO.listar();

        for (Pedido pedido : pedidos) {

            System.out.println(pedido.getCodigo() + " | " + pedido.getTipo() + " | $" + pedido.calcularPrecio() + " | " + pedido.getEstado());
        }

        System.out.println("Total pedidos: " + pedidos.size());
    }

    // PRUEBA 6: BUSQUEDA

    private static void probarBusqueda() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 6: BUSQUEDA ---");

        Pedido pedido = pedidoDAO.buscarPorCodigo("PED-0901");

        if (pedido != null) {

            System.out.println("Pedido encontrado: " + pedido.getCodigo());

            System.out.println("Clase: " + pedido.getClass().getSimpleName());

            System.out.println("Precio: $" + pedido.calcularPrecio());

        } else {

            System.out.println("ERROR: Pedido no encontrado.");
        }
    }

    // PRUEBA 7: MODIFICACION

    private static void probarModificacion() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 7: MODIFICACION ---");

        Pedido pedido = pedidoDAO.buscarPorCodigo("PED-0901");

        if (pedido instanceof Hamburguesa) {

            Hamburguesa hamburguesa = (Hamburguesa) pedido;

            System.out.println("Precio anterior: $" + hamburguesa.calcularPrecio());

            hamburguesa.setCantidad(3);
            hamburguesa.setCantidadCarnes(3);
            hamburguesa.setCombo(false);

            pedidoDAO.modificar(hamburguesa);

            Pedido actualizado = pedidoDAO.buscarPorCodigo("PED-0901");

            System.out.println("Cantidad actual: " + actualizado.getCantidad());

            System.out.println("Precio actualizado: $" + actualizado.calcularPrecio());
        }
    }

    // PRUEBA 8: CODIGO DUPLICADO

    private static void probarCodigoDuplicado(Cliente cliente) {

        System.out.println("\n--- PRUEBA 8: CODIGO DUPLICADO ---");

        Hamburguesa duplicado = new Hamburguesa(0, "PED-0901", LocalDateTime.now(), 1, "LOCAL", cliente, 1, false);

        try {

            pedidoDAO.agregar(duplicado);

            System.out.println("ERROR: Se permitió duplicar el código.");

        } catch (PersistenciaException e) {

            System.out.println("OK: Código duplicado rechazado.");
        }
    }

    // PRUEBA 9: AVANCE DE ESTADO

    private static void probarAvanceEstado() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 9: AVANCE DE ESTADO ---");

        Pedido pedido = pedidoDAO.buscarPorCodigo("PED-0901");

        int idPedido = pedido.getIdPedido();

        System.out.println("Estado inicial: " + pedido.getEstado());

        for (int i = 0; i < 3; i++) {

            pedidoDAO.avanzarEstado(idPedido);

            pedido = pedidoDAO.buscarPorCodigo("PED-0901");

            System.out.println("Nuevo estado: " + pedido.getEstado());
        }
    }

    // PRUEBAS 10, 11 Y 12: RESTRICCIONES R1

    private static void probarRestricciones() throws PersistenciaException {

        System.out.println("\n--- PRUEBAS 10, 11 Y 12: R1 ---");

        Pedido pedido = pedidoDAO.buscarPorCodigo("PED-0901");

        // Intentar avanzar desde ENTREGADO

        try {

            pedidoDAO.avanzarEstado(pedido.getIdPedido());

            System.out.println("ERROR: Se permitió avanzar.");

        } catch (PersistenciaException e) {

            System.out.println("OK: Avance bloqueado.");
        }

        // Intentar modificar un pedido entregado

        try {

            pedido.setCantidad(5);

            pedidoDAO.modificar(pedido);

            System.out.println("ERROR: Se permitió modificar.");

        } catch (PersistenciaException | IllegalStateException e) {

            System.out.println("OK: Modificación bloqueada.");
        }

        // Intentar eliminar un pedido entregado

        try {

            pedidoDAO.eliminar(pedido.getIdPedido());

            System.out.println("ERROR: Se permitió eliminar.");

        } catch (PersistenciaException e) {

            System.out.println("OK: Eliminación bloqueada.");
        }
    }

    // PRUEBA 13: ELIMINACION PERMITIDA

    private static void probarEliminacion() throws PersistenciaException {

        System.out.println("\n--- PRUEBA 13: ELIMINACION ---");

        Pedido pedido = pedidoDAO.buscarPorCodigo("PED-0902");

        pedidoDAO.eliminar(pedido.getIdPedido());

        Pedido eliminado = pedidoDAO.buscarPorCodigo("PED-0902");

        if (eliminado == null) {

            System.out.println("OK: Pizza eliminada correctamente.");

        } else {

            System.out.println("ERROR: La pizza sigue registrada.");
        }
    }
}
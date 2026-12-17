package org.example.sa_street_food.Test;

import org.example.sa_street_food.model.*;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class TestPedido {

    public static void main(String[] args) {

        Cliente cliente = new Cliente();

        cliente.setIdCliente(1);
        cliente.setRut("11111111-1");
        cliente.setNombre("Cliente Prueba");
        cliente.setTelefono("900000001");

        Hamburguesa hamburguesa = new Hamburguesa(0, "PED-0010", LocalDateTime.now(), 2, "LOCAL", cliente, 2, true);

        Pizza pizza = new Pizza(0, "PED-0011", LocalDateTime.now(), 1, "RETIRO", cliente, "FAMILIAR", 3);

        Completo completo = new Completo(0, "PED-0012", LocalDateTime.now(), 3, "LOCAL", cliente, "ITALIANO", "XL");

        ArrayList<Pedido> pedidos = new ArrayList<>();

        pedidos.add(hamburguesa);
        pedidos.add(pizza);
        pedidos.add(completo);

        for (Pedido pedido : pedidos) {

            System.out.println("Código: " + pedido.getCodigo());
            System.out.println("Tipo: " + pedido.getTipo());
            System.out.println("Precio: $" + pedido.calcularPrecio());
            System.out.println("Estado: " + pedido.getEstado());
            System.out.println("--------------------------");
        }
    }
}
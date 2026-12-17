package org.example.sa_street_food.Test;

import org.example.sa_street_food.dao.ClienteDAO;
import org.example.sa_street_food.dao.PersistenciaException;
import org.example.sa_street_food.model.Cliente;
import org.example.sa_street_food.service.ClienteDaoImplMySQL;

import java.util.ArrayList;

public class TestClienteDAO {

    public static void main(String[] args) {

        ClienteDAO dao = new ClienteDaoImplMySQL();

        try {

            ArrayList<Cliente> clientes = dao.listar();

            for (Cliente cliente : clientes) {

                System.out.println("ID: " + cliente.getIdCliente());

                System.out.println("RUT: " + cliente.getRut());

                System.out.println("Nombre: " + cliente.getNombre());

                System.out.println("Teléfono: " + cliente.getTelefono());

                System.out.println("----------------------");
            }

            System.out.println("Total de clientes: " + clientes.size());

        } catch (PersistenciaException e) {

            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
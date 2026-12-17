package org.example.sa_street_food.Test;

import org.example.sa_street_food.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConexion {

    public static void main(String[] args) {

        try (Connection conn = ConexionBD.conectar()) {

            System.out.println("Conexión exitosa a MySQL");
            System.out.println("Base de datos: " + conn.getCatalog());

        } catch (SQLException e) {

            System.out.println("Error de conexión");
            System.out.println(e.getMessage());

        }
    }
}
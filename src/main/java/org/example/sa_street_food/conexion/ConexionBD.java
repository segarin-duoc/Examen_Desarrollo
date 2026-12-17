package org.example.sa_street_food.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL="jdbc:mysql://localhost:3306/sa_street_food";

    private static final String USER="root";

    private static final String PASSWORD="Alfa3210";

    public static Connection conectar() throws SQLException{
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }
}

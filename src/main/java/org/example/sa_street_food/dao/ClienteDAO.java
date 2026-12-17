package org.example.sa_street_food.dao;

import org.example.sa_street_food.model.Cliente;
import java.util.ArrayList;

public interface ClienteDAO {
    void agregar(Cliente cliente) throws PersistenciaException;

    ArrayList<Cliente> listar() throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    void modificar(Cliente cliente) throws PersistenciaException;

    void eliminar(int idCliente) throws PersistenciaException;
}

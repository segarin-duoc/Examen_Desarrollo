package org.example.sa_street_food.dao;

import org.example.sa_street_food.model.Pedido;
import java.util.ArrayList;

public interface PedidoDAO {

    void agregar(Pedido pedido) throws PersistenciaException;

    ArrayList<Pedido> listar() throws PersistenciaException;

    Pedido buscarPorCodigo(String codigo)
            throws PersistenciaException;

    void modificar(Pedido pedido) throws PersistenciaException;

    void eliminar(int idPedido) throws PersistenciaException;

    void avanzarEstado(int idPedido) throws PersistenciaException;
}
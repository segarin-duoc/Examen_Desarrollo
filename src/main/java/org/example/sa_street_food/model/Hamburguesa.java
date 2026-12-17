package org.example.sa_street_food.model;

import java.time.LocalDateTime;

public class Hamburguesa extends Pedido implements IPreparable {

    private int cantidadCarnes;
    private boolean combo;

    public Hamburguesa() {
        super();
    }

    public Hamburguesa(int idPedido, String codigo, LocalDateTime fecha, int cantidad, String modalidad, Cliente cliente, int cantidadCarnes, boolean combo) {
        super(idPedido, codigo, fecha, cantidad, modalidad, cliente);
        setCantidadCarnes(cantidadCarnes);
        setCombo(combo);
    }

    public int getCantidadCarnes() {
        return cantidadCarnes;
    }

    public void setCantidadCarnes(int cantidadCarnes) {

        if (cantidadCarnes < 1 || cantidadCarnes > 3) {
            throw new IllegalArgumentException("La cantidad de carnes debe estar entre 1 y 3.");
        }

        this.cantidadCarnes = cantidadCarnes;
    }

    public boolean isCombo() {
        return combo;
    }

    public void setCombo(boolean combo) {
        this.combo = combo;
    }

    @Override
    public int calcularTiempoPreparacion() {
        return 10 + (cantidadCarnes - 1) * 3;
    }

    @Override
    public int calcularPrecio() {
        int precio = 4500;

        precio += (cantidadCarnes - 1) * 1500;

        if (combo) {
            precio += 2000;
        }

        return precio * getCantidad();
    }

    @Override
    public String getTipo() {
        return "HAMBURGUESA";
    }
}

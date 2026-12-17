package org.example.sa_street_food.model;

import java.time.LocalDateTime;

public class Completo extends Pedido implements IPreparable {

    private String variedad;
    private String tamano;

    public Completo() {
        super();
    }

    public Completo(int idPedido, String codigo, LocalDateTime fecha, int cantidad, String modalidad, Cliente cliente, String variedad, String tamano) {

        super(idPedido, codigo, fecha, cantidad, modalidad, cliente);

        setVariedad(variedad);
        setTamano(tamano);
    }

    public String getVariedad() {
        return variedad;
    }

    public void setVariedad(String variedad) {

        if (!"ITALIANO".equals(variedad) && !"DINAMICO".equals(variedad) && !"AS".equals(variedad)) {

            throw new IllegalArgumentException("La variedad no es valida!!!");
        }

        this.variedad = variedad;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {

        if (!"NORMAL".equals(tamano) && !"XL".equals(tamano)) {

            throw new IllegalArgumentException("Solo hay completos NORMAL y XL.");
        }

        this.tamano = tamano;
    }

    @Override
    public int calcularPrecio() {

        int precio;

        switch (variedad) {
            case "ITALIANO":
                precio = 2500;
                break;

            case "DINAMICO":
                precio = 2800;
                break;

            case "AS":
                precio = 3500;
                break;

            default:
                throw new IllegalStateException("Elija una variedad de completo valida!!!.");
        }

        if ("XL".equals(tamano)) {
            precio += 1000;
        }

        return precio * getCantidad();
    }

    @Override
    public String getTipo() {
        return "COMPLETO";
    }

    @Override
    public int calcularTiempoPreparacion() {
        return 5;
    }
}

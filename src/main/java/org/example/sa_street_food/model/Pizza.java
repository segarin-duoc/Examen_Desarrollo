package org.example.sa_street_food.model;

import java.time.LocalDateTime;

public class Pizza extends Pedido implements IPreparable {

    private String tamano;
    private int ingredientesExtra;

    public Pizza() {
        super();
    }

    public Pizza(int idPedido, String codigo, LocalDateTime fecha, int cantidad, String modalidad, Cliente cliente, String tamano, int ingredientesExtra) {

        super(idPedido, codigo, fecha, cantidad, modalidad, cliente);

        setTamano(tamano);
        setIngredientesExtra(ingredientesExtra);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {

        if (!"INDIVIDUAL".equals(tamano) && !"MEDIANA".equals(tamano) && !"FAMILIAR".equals(tamano)) {

            throw new IllegalArgumentException("El tamaño de la pizza no es válido.");
        }

        this.tamano = tamano;
    }

    public int getIngredientesExtra() {
        return ingredientesExtra;
    }

    public void setIngredientesExtra(int ingredientesExtra) {

        if (ingredientesExtra < 0 || ingredientesExtra > 5) {
            throw new IllegalArgumentException("Los ingredientes extra deben estar entre 0 y 5.");
        }

        this.ingredientesExtra = ingredientesExtra;
    }

    @Override
    public int calcularPrecio() {

        int precio;

        switch (tamano) {
            case "INDIVIDUAL":
                precio = 5000;
                break;

            case "MEDIANA":
                precio = 8000;
                break;

            case "FAMILIAR":
                precio = 12000;
                break;

            default:
                throw new IllegalStateException("Tamaño de pizza no valido!!!.");
        }

        precio += ingredientesExtra * 1000;

        return precio * getCantidad();
    }

    @Override
    public String getTipo() {
        return "PIZZA";
    }

    @Override
    public int calcularTiempoPreparacion() {

        switch (tamano) {
            case "INDIVIDUAL":
                return 15;

            case "MEDIANA":
                return 20;

            case "FAMILIAR":
                return 25;

            default:
                throw new IllegalStateException("Tiempo no valido!!.");
        }
    }

    @Override
    public String toString() {
        return "Pizza{" + "tamano='" + tamano + '\'' + ", ingredientesExtra=" + ingredientesExtra + '}';
    }
}
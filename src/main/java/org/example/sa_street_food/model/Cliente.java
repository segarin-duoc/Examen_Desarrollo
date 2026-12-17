package org.example.sa_street_food.model;

public class Cliente {
    private int idCliente;
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String telefono, String nombre, String rut, int idCliente) {
        setTelefono(telefono);
        setNombre(nombre);
        setRut(rut);
        this.idCliente = idCliente;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut.trim().length() > 12) {
            throw new IllegalArgumentException("El rut no puede tener más de 12 caracteres!!!");
        }
        this.rut = rut.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio!!!");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isEmpty()) {
            throw new IllegalArgumentException("El telefono no puede estar vacio!!!");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return "Cliente{" + "idCliente=" + idCliente + ", rut='" + rut + '\'' + ", nombre='" + nombre + '\'' + ", telefono='" + telefono + '\'' + '}';
    }
}

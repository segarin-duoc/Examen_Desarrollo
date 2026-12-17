package org.example.sa_street_food.model;

import java.time.LocalDateTime;

public abstract class Pedido {
    private int idPedido;
    private String codigo;
    private LocalDateTime fecha;
    private int cantidad;
    private String modalidad;
    private String estado;
    private Cliente cliente;

    public abstract int calcularPrecio();

    public abstract String getTipo();

    public Pedido() {
        this.estado = "RECIBIDO";
        this.fecha = LocalDateTime.now();
    }

    public Pedido(int idPedido, String codigo, LocalDateTime fecha, int cantidad, String modalidad, Cliente cliente) {
        this();
        setIdPedido(idPedido);
        setCodigo(codigo);
        setFecha(fecha);
        setCantidad(cantidad);
        setModalidad(modalidad);
        setCliente(cliente);
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        if (idPedido < 0) {
            throw new IllegalArgumentException("Id del pedido no puede ser negativo");
        }
        this.idPedido = idPedido;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("PED-[0-9]{4}")) {
            throw new IllegalArgumentException("El codigo debe tener formato PED-0000");
        }

        if (this.codigo != null && !codigo.equals(this.codigo)) {
            throw new IllegalArgumentException("El codigo de pedido no puede modificarse");
        }
        this.codigo = codigo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Fecha de pedido no puede estar vacia");
        }
        this.fecha = fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {

        if (cantidad < 1 || cantidad > 10) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 10.");
        }

        this.cantidad = cantidad;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {

        if (!"LOCAL".equals(modalidad) && !"RETIRO".equals(modalidad)) {
            throw new IllegalArgumentException("La modalidad debe ser LOCAL o RETIRO.");
        }

        this.modalidad = modalidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        this.cliente = cliente;
    }

    public void avanzarEstado() {

        switch (estado) {

            case "RECIBIDO":
                estado = "EN_PREPARACION";
                break;

            case "EN_PREPARACION":
                estado = "LISTO";
                break;

            case "LISTO":
                estado = "ENTREGADO";
                break;

            case "ENTREGADO":
                throw new IllegalStateException("El pedido ya fue entregado.");

            default:
                throw new IllegalStateException("Estado del pedido inválido.");
        }
    }

    public boolean esModificable() {
        return !"ENTREGADO".equals(estado);
    }

    @Override
    public String toString() {
        return "Pedido{" + "idPedido=" + idPedido + ", codigo='" + codigo + '\'' + ", fecha=" + fecha + ", cantidad=" + cantidad + ", modalidad='" + modalidad + '\'' + ", estado='" + estado + '\'' + ", cliente=" + cliente + '}';
    }
}

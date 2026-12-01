package com.example.gestionycatalogoart.modelo;

import java.time.LocalDateTime;

//Tabla ventas, venta directa de una pieza
public class Venta {

    private int idVenta;
    private Pieza pieza;
    private Cliente cliente;
    private LocalDateTime fechaVenta;
    private double precioVenta;
    private String metodoPago;

    public Venta() {
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(LocalDateTime fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getNombrePieza() {
        return pieza == null ? "" : pieza.getNombrePieza();
    }

    public String getNombreCliente() {
        return cliente == null ? "" : cliente.getNombreCliente();
    }
}

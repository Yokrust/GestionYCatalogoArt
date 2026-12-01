package com.example.gestionycatalogoart.modelo;

import java.time.LocalDate;
import java.util.List;

//tabla Prestamos, prestamos temporales de piezas a terceros o instituciones
public class Prestamo {

    public static final String ACTIVO = "Activo";
    public static final String DEVUELTO = "Devuelto";
    public static final String VENCIDO = "Vencido";

    public static final List<String> ESTADOS = List.of(ACTIVO, DEVUELTO, VENCIDO);

    private int idPrestamo;
    private Pieza pieza;
    private Cliente cliente;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucionEstimada;
    private LocalDate fechaDevolucionReal;
    private String estadoPrestamo = ACTIVO;

    public Prestamo() {
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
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

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucionEstimada() {
        return fechaDevolucionEstimada;
    }

    public void setFechaDevolucionEstimada(LocalDate fechaDevolucionEstimada) {
        this.fechaDevolucionEstimada = fechaDevolucionEstimada;
    }

    public LocalDate getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(LocalDate fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public String getEstadoPrestamo() {
        return estadoPrestamo;
    }

    public void setEstadoPrestamo(String estadoPrestamo) {
        this.estadoPrestamo = estadoPrestamo;
    }

    public String getNombrePieza() {
        return pieza == null ? "" : pieza.getNombrePieza();
    }

    public String getNombreCliente() {
        return cliente == null ? "" : cliente.getNombreCliente();
    }
}

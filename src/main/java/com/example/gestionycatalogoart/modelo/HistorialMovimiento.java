package com.example.gestionycatalogoart.modelo;

import java.time.LocalDateTime;

//Tabla Historial_Movimientos, historial de cambios de estado y traslados de las piezas
public class HistorialMovimiento {

    private int idHistorial;
    private Pieza pieza;
    private Usuario usuario;
    private String estadoAnterior;
    private String estadoNuevo;
    private String ubicacionAnterior;
    private String ubicacionNueva;
    private LocalDateTime fechaMovimiento;

    public HistorialMovimiento() {
    }

    public int getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(int idHistorial) {
        this.idHistorial = idHistorial;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getUbicacionAnterior() {
        return ubicacionAnterior;
    }

    public void setUbicacionAnterior(String ubicacionAnterior) {
        this.ubicacionAnterior = ubicacionAnterior;
    }

    public String getUbicacionNueva() {
        return ubicacionNueva;
    }

    public void setUbicacionNueva(String ubicacionNueva) {
        this.ubicacionNueva = ubicacionNueva;
    }

    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(LocalDateTime fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }

    public String getNombreUsuario() {
        return usuario == null ? "" : usuario.getNombre();
    }
}

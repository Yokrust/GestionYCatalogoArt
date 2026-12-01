package com.example.gestionycatalogoart.modelo;

import java.time.LocalDateTime;

//Tabla Solicitudes_Interes, consultas enviadas por visitantes desde el catalogo publico
public class SolicitudInteres {

    private int idSolicitud;
    private Pieza pieza;
    private String nombreInteresado;
    private String correoInteresado;
    private String telefonoInteresado;
    private String mensaje;
    private LocalDateTime fechaSolicitud;
    private boolean atendido;

    public SolicitudInteres() {
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(int idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public String getNombreInteresado() {
        return nombreInteresado;
    }

    public void setNombreInteresado(String nombreInteresado) {
        this.nombreInteresado = nombreInteresado;
    }

    public String getCorreoInteresado() {
        return correoInteresado;
    }

    public void setCorreoInteresado(String correoInteresado) {
        this.correoInteresado = correoInteresado;
    }

    public String getTelefonoInteresado() {
        return telefonoInteresado;
    }

    public void setTelefonoInteresado(String telefonoInteresado) {
        this.telefonoInteresado = telefonoInteresado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public boolean isAtendido() {
        return atendido;
    }

    public void setAtendido(boolean atendido) {
        this.atendido = atendido;
    }

    public String getNombrePieza() {
        return pieza == null ? "" : pieza.getNombrePieza();
    }
}

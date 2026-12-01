package com.example.gestionycatalogoart.modelo;

import java.util.List;

//Tabla Clientes, compradores, coleccionistas o instituciones.
public class Cliente {

    public static final List<String> TIPOS = List.of("Cliente", "Galería", "Boutique", "Fotógrafo", "Otro");

    private int idCliente;
    private String nombreCliente;
    private String tipoCliente;
    private String telefonoCliente;
    private String correoCliente;

    public Cliente() {
    }

    public Cliente(int idCliente, String nombreCliente, String tipoCliente, String telefonoCliente, String correoCliente) {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.tipoCliente = tipoCliente;
        this.telefonoCliente = telefonoCliente;
        this.correoCliente = correoCliente;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public void setCorreoCliente(String correoCliente) {
        this.correoCliente = correoCliente;
    }

    @Override
    public String toString() {
        return nombreCliente;
    }
}

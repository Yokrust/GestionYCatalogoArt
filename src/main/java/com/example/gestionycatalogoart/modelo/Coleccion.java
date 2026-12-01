package com.example.gestionycatalogoart.modelo;

//Tabla colecciones, series en las que se agrupan las piezas.
public class Coleccion {

    private int idColeccion;
    private String nombreColeccion;
    private String descripcionColeccion;
    private boolean activa;

    public Coleccion() {
        this.activa = true;
    }

    public Coleccion(int idColeccion, String nombreColeccion, String descripcionColeccion, boolean activa) {
        this.idColeccion = idColeccion;
        this.nombreColeccion = nombreColeccion;
        this.descripcionColeccion = descripcionColeccion;
        this.activa = activa;
    }

    public int getIdColeccion() {
        return idColeccion;
    }

    public void setIdColeccion(int idColeccion) {
        this.idColeccion = idColeccion;
    }

    public String getNombreColeccion() {
        return nombreColeccion;
    }

    public void setNombreColeccion(String nombreColeccion) {
        this.nombreColeccion = nombreColeccion;
    }

    public String getDescripcionColeccion() {
        return descripcionColeccion;
    }

    public void setDescripcionColeccion(String descripcionColeccion) {
        this.descripcionColeccion = descripcionColeccion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return nombreColeccion;
    }
}

package com.example.gestionycatalogoart.modelo;

//Tabla Fotografias
public class Fotografia {

    private int idFotografia;
    private int idPieza;
    private String urlImagen;
    private boolean esPrincipal;

    public Fotografia() {
    }

    public Fotografia(int idFotografia, int idPieza, String urlImagen, boolean esPrincipal) {
        this.idFotografia = idFotografia;
        this.idPieza = idPieza;
        this.urlImagen = urlImagen;
        this.esPrincipal = esPrincipal;
    }

    public int getIdFotografia() {
        return idFotografia;
    }

    public void setIdFotografia(int idFotografia) {
        this.idFotografia = idFotografia;
    }

    public int getIdPieza() {
        return idPieza;
    }

    public void setIdPieza(int idPieza) {
        this.idPieza = idPieza;
    }

    public String getUrlImagen() {
        return urlImagen;
    }

    public void setUrlImagen(String urlImagen) {
        this.urlImagen = urlImagen;
    }

    public boolean isEsPrincipal() {
        return esPrincipal;
    }

    public void setEsPrincipal(boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }

    @Override
    public String toString() {
        return urlImagen;
    }
}

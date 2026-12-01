package com.example.gestionycatalogoart.modelo;

/** Tabla Tecnicas: tecnicas artisticas empleadas en las piezas. */
public class Tecnica {

    private int idTecnica;
    private String nombreTecnica;
    private String descripcionTecnica;

    public Tecnica() {
    }

    public Tecnica(int idTecnica, String nombreTecnica, String descripcionTecnica) {
        this.idTecnica = idTecnica;
        this.nombreTecnica = nombreTecnica;
        this.descripcionTecnica = descripcionTecnica;
    }

    public int getIdTecnica() {
        return idTecnica;
    }

    public void setIdTecnica(int idTecnica) {
        this.idTecnica = idTecnica;
    }

    public String getNombreTecnica() {
        return nombreTecnica;
    }

    public void setNombreTecnica(String nombreTecnica) {
        this.nombreTecnica = nombreTecnica;
    }

    public String getDescripcionTecnica() {
        return descripcionTecnica;
    }

    public void setDescripcionTecnica(String descripcionTecnica) {
        this.descripcionTecnica = descripcionTecnica;
    }

    /** Lo que muestra un ComboBox. */
    @Override
    public String toString() {
        return nombreTecnica;
    }
}

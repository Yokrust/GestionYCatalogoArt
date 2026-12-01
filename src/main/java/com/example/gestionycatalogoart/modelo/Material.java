package com.example.gestionycatalogoart.modelo;

//Tabla Materiales, materiales utilizados para crear las piezas
public class Material {

    private int idMaterial;
    private String nombreMaterial;
    private String descripcionMaterial;

    public Material() {
    }

    public Material(int idMaterial, String nombreMaterial, String descripcionMaterial) {
        this.idMaterial = idMaterial;
        this.nombreMaterial = nombreMaterial;
        this.descripcionMaterial = descripcionMaterial;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public void setNombreMaterial(String nombreMaterial) {
        this.nombreMaterial = nombreMaterial;
    }

    public String getDescripcionMaterial() {
        return descripcionMaterial;
    }

    public void setDescripcionMaterial(String descripcionMaterial) {
        this.descripcionMaterial = descripcionMaterial;
    }

    /** Lo que muestra un ComboBox. */
    @Override
    public String toString() {
        return nombreMaterial;
    }
}

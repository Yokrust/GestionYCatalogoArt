package com.example.gestionycatalogoart.modelo;

//Tabla Piezas_Material, materiales empleados en una pieza
public class PiezaMaterial {

    private Pieza pieza;
    private Material material;
    private String cantidadAprox;

    public PiezaMaterial() {
    }

    public PiezaMaterial(Pieza pieza, Material material, String cantidadAprox) {
        this.pieza = pieza;
        this.material = material;
        this.cantidadAprox = cantidadAprox;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public String getCantidadAprox() {
        return cantidadAprox;
    }

    public void setCantidadAprox(String cantidadAprox) {
        this.cantidadAprox = cantidadAprox;
    }

    public String getNombreMaterial() {
        return material == null ? "" : material.getNombreMaterial();
    }

    @Override
    public String toString() {
        return getNombreMaterial() + (cantidadAprox == null || cantidadAprox.isEmpty() ? "" : " (" + cantidadAprox + ")");
    }
}

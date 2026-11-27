package com.example.gestionycatalogoart;

public class Pieza {
    private int id;
    //id debe ser unico e inmutable
    private String nombre;
    private String puesto;
    private double salario;

    public Pieza(int id, String nombre, String puesto, double salario) {
        this.id = id;
        this.nombre = nombre;
        this.puesto = puesto;
        this.salario = salario;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getPuesto() {
        return puesto;
    }
    public double getSalario() {
        return salario;
    }

    @Override
    public String toString() {
        return id + " " + nombre + " " + puesto + " " + salario;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }
}

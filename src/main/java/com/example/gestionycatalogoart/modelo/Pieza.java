package com.example.gestionycatalogoart.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//Tabla Piezas, cada obra del inventario con su estado y ubicacion
public class Pieza {

    public static final List<String> ESTADOS = List.of(
            "En proceso", "En taller", "En exhibición", "Prestada",
            "En reparación", "Vendida", "Archivada");

    private int idPieza;
    private Coleccion coleccion;
    private Tecnica tecnica;
    private String nombrePieza;
    private String tipo;
    private String concepto;
    private String medidas;
    private double precio;
    private String estado = "En proceso";
    private String ubicacionActual;
    private boolean visiblePublico;
    private LocalDate fechaCreacion;
    private List<PiezaMaterial> materiales = new ArrayList<>();
    private List<Fotografia> fotografias = new ArrayList<>();

    public Pieza() {
    }

    public int getIdPieza() {
        return idPieza;
    }

    public void setIdPieza(int idPieza) {
        this.idPieza = idPieza;
    }

    public Coleccion getColeccion() {
        return coleccion;
    }

    public void setColeccion(Coleccion coleccion) {
        this.coleccion = coleccion;
    }

    public Tecnica getTecnica() {
        return tecnica;
    }

    public void setTecnica(Tecnica tecnica) {
        this.tecnica = tecnica;
    }

    public String getNombrePieza() {
        return nombrePieza;
    }

    public void setNombrePieza(String nombrePieza) {
        this.nombrePieza = nombrePieza;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public String getMedidas() {
        return medidas;
    }

    public void setMedidas(String medidas) {
        this.medidas = medidas;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getUbicacionActual() {
        return ubicacionActual;
    }

    public void setUbicacionActual(String ubicacionActual) {
        this.ubicacionActual = ubicacionActual;
    }

    public boolean isVisiblePublico() {
        return visiblePublico;
    }

    public void setVisiblePublico(boolean visiblePublico) {
        this.visiblePublico = visiblePublico;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<PiezaMaterial> getMateriales() {
        return materiales;
    }

    public void setMateriales(List<PiezaMaterial> materiales) {
        this.materiales = materiales;
    }

    public List<Fotografia> getFotografias() {
        return fotografias;
    }

    public void setFotografias(List<Fotografia> fotografias) {
        this.fotografias = fotografias;
    }

    //Getters para las columnas de TableView (PropertyValueFactory("nombreColeccion")..)

    public String getNombreColeccion() {
        return coleccion == null ? "" : coleccion.getNombreColeccion();
    }

    public String getNombreTecnica() {
        return tecnica == null ? "" : tecnica.getNombreTecnica();
    }

    @Override
    public String toString() {
        return idPieza + " - " + nombrePieza;
    }
}

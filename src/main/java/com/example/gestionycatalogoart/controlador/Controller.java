package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;

public interface Controller {
    //Metodo utilizado para inicilizar los DAO dentro de los controladores y
    //mandar a llamar los metodos para cargar los datos a las vistas
    void setConexion(ConexionBD conexion);
}

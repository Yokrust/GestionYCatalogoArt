package com.example.gestionycatalogoart.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private final String url;
    private final String usuario;
    private final String password;

    public ConexionBD(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    public Connection getConexion() throws SQLException {
        DriverManager.setLoginTimeout(10); // espera maximo 10 segundos
        return DriverManager.getConnection(url, usuario, password);
    }

    public boolean probarConexion() {
        try (Connection conn = getConexion()) {
            return conn.isValid(2);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

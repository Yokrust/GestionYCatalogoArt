package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas

import com.example.gestionycatalogoart.modelo.Coleccion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ColeccionDAO {
    private final ConexionBD conexionBD;

    public ColeccionDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    private Coleccion mapear(ResultSet rs) throws SQLException {
        return new Coleccion(
                rs.getInt("id_coleccion"),
                rs.getString("nombre_coleccion"),
                rs.getString("descripcion_coleccion"),
                rs.getBoolean("activa"));
    }

    //C - Create (INSERT)
    public void insertar(Coleccion coleccion) throws SQLException{
        String sql = "INSERT INTO Colecciones (nombre_coleccion, descripcion_coleccion, activa) " +
                "VALUES (?, ?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, coleccion.getNombreColeccion());
            ps.setString(2, coleccion.getDescripcionColeccion());
            ps.setBoolean(3, coleccion.isActiva());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    coleccion.setIdColeccion(claves.getInt(1));
                }
            }
        }
    }

    //R - Read (SELECT)
    public List<Coleccion> listar() throws SQLException {
        String sql = "SELECT id_coleccion, nombre_coleccion, descripcion_coleccion, activa " +
                "FROM Colecciones ORDER BY nombre_coleccion";
        List<Coleccion> colecciones = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                colecciones.add(mapear(rs));
            }
        }
        return colecciones;
    }

    //U - Update (UPDATE)
    public void actualizar(Coleccion coleccion) throws SQLException{
        String sql = "UPDATE Colecciones SET nombre_coleccion = ?, descripcion_coleccion = ?, activa = ? " +
                "WHERE id_coleccion = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, coleccion.getNombreColeccion());
            ps.setString(2, coleccion.getDescripcionColeccion());
            ps.setBoolean(3, coleccion.isActiva());
            ps.setInt(4, coleccion.getIdColeccion());
            ps.executeUpdate();
             }
    }

    //D - Delete (DELETE)
    public void eliminar(int idColeccion) throws SQLException{
        String sql = "DELETE FROM Colecciones WHERE id_coleccion = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idColeccion);
            ps.executeUpdate();
             }
    }

}

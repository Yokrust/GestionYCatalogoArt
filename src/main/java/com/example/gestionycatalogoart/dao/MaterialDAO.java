package com.example.gestionycatalogoart.dao;

import com.example.gestionycatalogoart.modelo.Material;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//Correspondiente a Uriel Burrola
public class MaterialDAO {

    private final ConexionBD conexionBD;

    public MaterialDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    //C - Create (INSERT)
    public void insertar(Material material) throws SQLException {
        String sql = "INSERT INTO Materiales (nombre_material, descripcion_material) " +
                "VALUES (?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, vacioANull(material.getNombreMaterial()));
            ps.setString(2, vacioANull(material.getDescripcionMaterial()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    material.setIdMaterial(claves.getInt(1));
                }
            }
        }
    }

    //R - Read (SELECT)
    public List<Material> listar() throws SQLException {
        String sql = "SELECT id_material, nombre_material, descripcion_material " +
                "FROM Materiales ORDER BY nombre_material";
        List<Material> materiales = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                materiales.add(mapear(rs));
            }
        }
        return materiales;
    }

    //Buscar por nombre
    public List<Material> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT id_material, nombre_material, descripcion_material " +
                "FROM Materiales WHERE nombre_material LIKE ? ORDER BY nombre_material";
        List<Material> materiales = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (texto == null ? "" : texto.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materiales.add(mapear(rs));
                }
            }
        }
        return materiales;
    }

    //U - Update (UPDATE)
    public void actualizar(Material material) throws SQLException {
        String sql = "UPDATE Materiales SET nombre_material = ?, descripcion_material = ? " +
                "WHERE id_material = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vacioANull(material.getNombreMaterial()));
            ps.setString(2, vacioANull(material.getDescripcionMaterial()));
            ps.setInt(3, material.getIdMaterial());
            ps.executeUpdate();
        }
    }

    //D - Delete (DELETE)
    public void eliminar(int idMaterial) throws SQLException {
        String sql = "DELETE FROM Materiales WHERE id_material = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMaterial);
            ps.executeUpdate();
        }
    }

    private Material mapear(ResultSet rs) throws SQLException {
        return new Material(
                rs.getInt("id_material"),
                rs.getString("nombre_material"),
                rs.getString("descripcion_material"));
    }

    private String vacioANull(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }
}

package com.example.gestionycatalogoart.dao;
//Correspondiente a Uriel Burrola

import com.example.gestionycatalogoart.modelo.Tecnica;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TecnicaDAO {

    private final ConexionBD conexionBD;

    public TecnicaDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    private Tecnica mapear(ResultSet rs) throws SQLException {
        return new Tecnica(
                rs.getInt("id_tecnica"),
                rs.getString("nombre_tecnica"),
                rs.getString("descripcion_tecnica")
        );
    }

    private String vacioANull(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }

    // C - Create (INSERT)
    public void insertar(Tecnica tecnica) throws SQLException {
        String sql = "INSERT INTO Tecnicas (nombre_tecnica, descripcion_tecnica) " +
                "VALUES (?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tecnica.getNombreTecnica().trim());
            ps.setString(2, vacioANull(tecnica.getDescripcionTecnica()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    tecnica.setIdTecnica(claves.getInt(1));
                }
            }
        }
    }

    // R - Read (SELECT)
    public List<Tecnica> listar() throws SQLException {
        String sql = "SELECT id_tecnica, nombre_tecnica, descripcion_tecnica " +
                "FROM Tecnicas ORDER BY nombre_tecnica";
        List<Tecnica> tecnicas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tecnicas.add(mapear(rs));
            }
        }
        return tecnicas;
    }

    // Buscar por ID
    public Tecnica buscarPorId(int idTecnica) throws SQLException {
        String sql = "SELECT id_tecnica, nombre_tecnica, descripcion_tecnica " +
                "FROM Tecnicas WHERE id_tecnica = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTecnica);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // Buscar por nombre
    public List<Tecnica> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT id_tecnica, nombre_tecnica, descripcion_tecnica " +
                "FROM Tecnicas WHERE nombre_tecnica LIKE ? ORDER BY nombre_tecnica";
        List<Tecnica> tecnicas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (texto == null ? "" : texto.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tecnicas.add(mapear(rs));
                }
            }
        }
        return tecnicas;
    }

    // U - Update (UPDATE)
    public void actualizar(Tecnica tecnica) throws SQLException {
        String sql = "UPDATE Tecnicas SET nombre_tecnica = ?, descripcion_tecnica = ? " +
                "WHERE id_tecnica = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tecnica.getNombreTecnica().trim());
            ps.setString(2, vacioANull(tecnica.getDescripcionTecnica()));
            ps.setInt(3, tecnica.getIdTecnica());
            ps.executeUpdate();
        }
    }

    // D - Delete (DELETE)
    public void eliminar(int idTecnica) throws SQLException {
        String sql = "DELETE FROM Tecnicas WHERE id_tecnica = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTecnica);
            ps.executeUpdate();
        }
    }
}

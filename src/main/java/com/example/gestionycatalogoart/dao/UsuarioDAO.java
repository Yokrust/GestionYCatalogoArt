package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.example.gestionycatalogoart.modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class UsuarioDAO {
    private final ConexionBD conexionBD;

    public UsuarioDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nombre"),
                rs.getString("username"),
                null,
                rs.getString("rol"),
                rs.getBoolean("activo"));
    }

    //Autenticar, login
    public Usuario autenticar(String username, String password) throws SQLException {
        String sql = "SELECT id_usuario, nombre, username, rol, activo FROM Usuarios " +
                "WHERE username = ? AND password_hash = SHA2(?, 256) AND activo = TRUE";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }


    //C - Create (INSERT)
    public void insertar(Usuario usuario, String password) throws SQLException {
        String sql = "INSERT INTO Usuarios (nombre, username, password_hash, rol, activo) " +
                "VALUES (?, ?, SHA2(?, 256), ?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getUsername());
            ps.setString(3, password);
            ps.setString(4, usuario.getRol());
            ps.setBoolean(5, usuario.isActivo());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    usuario.setIdUsuario(claves.getInt(1));
                }
            }
        }
    }


    //R - Read (SELECT)
    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT id_usuario, nombre, username, rol, activo " +
                "FROM Usuarios ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        }
        return usuarios;
    }

    //U - Update (UPDATE)
    public void actualizar(Usuario usuario) throws SQLException{
        String sql = "UPDATE Usuarios SET nombre = ?, username = ?, rol = ?, activo = ? " +
                "WHERE id_usuario = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getUsername());
            ps.setString(3, usuario.getRol());
            ps.setBoolean(3, usuario.isActivo());
            ps.setInt(4, usuario.getIdUsuario());
            ps.executeUpdate();
        }
    }

    //U - Update (Contraseña)
    public void cambiarPassword(int idUsuario, String nuevaPassword) throws SQLException{
        if (nuevaPassword == null || nuevaPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacia");
        }
        String sql = "UPDATE Usuarios SET password_hash = SHA2(?, 256) WHERE id_usuario = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevaPassword);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    //D - Delete (DELETE)
    public void eliminar(int idUsuario) throws SQLException{
        String sql = "DELETE FROM Usuarios WHERE id_usuario = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    //
}

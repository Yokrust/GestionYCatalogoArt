package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas
import com.example.gestionycatalogoart.modelo.Cliente;
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.mysql.cj.xdevapi.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class ClienteDAO {
    private final ConexionBD conexionBD;

    public ClienteDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("tipo_cliente"),
                rs.getString("telefono_cliente"),
                rs.getString("correo_cliente"));
    }

    private String vacioANull(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }


    //C - Create (INSERT)
    public void insertar(Cliente cliente) throws SQLException{
        String sql = "INSERT INTO Clientes (nombre_cliente, tipo_cliente, telefono_cliente, correo_cliente) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombreCliente());
            ps.setString(2, cliente.getTipoCliente());
            ps.setString(3, vacioANull(cliente.getTelefonoCliente()));
            ps.setString(4, vacioANull(cliente.getCorreoCliente()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setIdCliente(claves.getInt(1));
                }
            }
        }
    }

    //Buscar por nombre
    public List<Cliente> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT id_cliente, nombre_cliente, tipo_cliente, telefono_cliente, correo_cliente " +
                "FROM Clientes WHERE nombre_cliente LIKE ? ORDER BY nombre_cliente";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (texto == null ? "" : texto.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapear(rs));
                }
            }
        }
        return clientes;
    }

    //R - Read (SELECT)
    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT id_cliente, nombre_cliente, tipo_cliente, telefono_cliente, correo_cliente " +
                "FROM Clientes ORDER BY nombre_cliente";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        }
        return clientes;
    }

    //U - Update (UPDATE)
    public void actualizar(Cliente cliente) throws SQLException{
        String sql = "UPDATE Clientes SET nombre_cliente = ?, tipo_cliente = ?, telefono_cliente = ?, correo_cliente = ? " +
                "WHERE id_cliente = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCliente());
            ps.setString(2, cliente.getTipoCliente());
            ps.setString(3, vacioANull(cliente.getTelefonoCliente()));
            ps.setString(4, vacioANull(cliente.getCorreoCliente()));
            ps.setInt(5, cliente.getIdCliente());
            ps.executeUpdate();
        }
    }

    //D - Delete (DELETE)
    public void eliminar(int idCliente) throws SQLException{
        String sql = "DELETE FROM Clientes WHERE id_cliente = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.executeUpdate();
        }
    }
}

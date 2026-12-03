package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.SolicitudInteres;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
public class SolicitudInteresDAO {
    private final ConexionBD conexionBD;

    public SolicitudInteresDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }
    private SolicitudInteres mapear(ResultSet rs) throws SQLException {
        Pieza pieza = new Pieza();
        pieza.setIdPieza(rs.getInt("id_pieza"));
        pieza.setNombrePieza(rs.getString("nombre_pieza"));

        SolicitudInteres solicitud = new SolicitudInteres();
        solicitud.setIdSolicitud(rs.getInt("id_solicitud"));
        solicitud.setPieza(pieza);
        solicitud.setNombreInteresado(rs.getString("nombre_interesado"));
        solicitud.setCorreoInteresado(rs.getString("correo_interesado"));
        solicitud.setTelefonoInteresado(rs.getString("telefono_interesado"));
        solicitud.setMensaje(rs.getString("mensaje"));
        solicitud.setFechaSolicitud(rs.getObject("fecha_solicitud", LocalDateTime.class));
        solicitud.setAtendido(rs.getBoolean("atendido"));
        return solicitud;
    }

    private String vacioANull(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }

    //C - Create (INSERT)
    public void insertar(SolicitudInteres solicitud) throws SQLException {
        LocalDateTime fecha = solicitud.getFechaSolicitud() != null
                ? solicitud.getFechaSolicitud() : LocalDateTime.now();

        String sql = "INSERT INTO Solicitudes_Interes (id_pieza, nombre_interesado, correo_interesado, " +
                "telefono_interesado, mensaje, fecha_solicitud) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, solicitud.getPieza().getIdPieza());
            ps.setString(2, solicitud.getNombreInteresado());
            ps.setString(3, solicitud.getCorreoInteresado());
            ps.setString(4, vacioANull(solicitud.getTelefonoInteresado()));
            ps.setString(5, solicitud.getMensaje());
            ps.setObject(6, fecha);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    solicitud.setIdSolicitud(claves.getInt(1));
                }
            }
            solicitud.setFechaSolicitud(fecha);
        }
    }

    //R - Read (SELECT)
    public List<SolicitudInteres> listarPendientes() throws SQLException {
        String sql = "SELECT s.id_solicitud, s.id_pieza, p.nombre_pieza, s.nombre_interesado, s.correo_interesado, " +
                "s.telefono_interesado, s.mensaje, s.fecha_solicitud, s.atendido " +
                "FROM Solicitudes_Interes s JOIN Piezas p ON p.id_pieza = s.id_pieza " +
                "WHERE s.atendido = FALSE " +
                "ORDER BY s.fecha_solicitud ASC";
        List<SolicitudInteres> solicitudes = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                solicitudes.add(mapear(rs));
            }
        }
        return solicitudes;
    }

    //R - Read (SELECT) las mas recientes
    public List<SolicitudInteres> listar() throws SQLException {
        String sql = "SELECT s.id_solicitud, s.id_pieza, p.nombre_pieza, s.nombre_interesado, s.correo_interesado, " +
                "s.telefono_interesado, s.mensaje, s.fecha_solicitud, s.atendido " +
                "FROM Solicitudes_Interes s JOIN Piezas p ON p.id_pieza = s.id_pieza " +
                "ORDER BY s.fecha_solicitud DESC";
        List<SolicitudInteres> solicitudes = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                solicitudes.add(mapear(rs));
            }
        }
        return solicitudes;
    }


    //U - Update (UPDATE)
    public void marcarAtendido(int idSolicitud, boolean atendido) throws SQLException {
        String sql = "UPDATE Solicitudes_Interes SET atendido = ? WHERE id_solicitud = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, atendido);
            ps.setInt(2, idSolicitud);
            ps.executeUpdate();
        }
    }


    //D - Delete (DELETE)
    public void eliminar(int idSolicitud) throws SQLException{
        String sql = "DELETE FROM Solicitudes_Interes WHERE id_solicitud = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            ps.executeUpdate();
        }
    }

}

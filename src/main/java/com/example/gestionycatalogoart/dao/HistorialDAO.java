package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas
import com.example.gestionycatalogoart.modelo.HistorialMovimiento;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistorialDAO {
    private final ConexionBD conexionBD;
    public HistorialDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    private HistorialMovimiento mapear(ResultSet rs) throws SQLException {
        Pieza pieza = new Pieza();
        pieza.setIdPieza(rs.getInt("id_pieza"));

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("id_usuario"));
        usuario.setNombre(rs.getString("nombre"));

        HistorialMovimiento movimiento = new HistorialMovimiento();
        movimiento.setIdHistorial(rs.getInt("id_historial"));
        movimiento.setPieza(pieza);
        movimiento.setUsuario(usuario);
        movimiento.setEstadoAnterior(rs.getString("estado_anterior"));
        movimiento.setEstadoNuevo(rs.getString("estado_nuevo"));
        movimiento.setUbicacionAnterior(rs.getString("ubicacion_anterior"));
        movimiento.setUbicacionNueva(rs.getString("ubicacion_nueva"));
        movimiento.setFechaMovimiento(rs.getObject("fecha_movimiento", LocalDateTime.class));
        return movimiento;
    }

    //C - Create(INSERT)
    public void insertar(Connection conn, HistorialMovimiento movimiento) throws SQLException {
        LocalDateTime fecha = movimiento.getFechaMovimiento() != null
                ? movimiento.getFechaMovimiento() : LocalDateTime.now();

        String sql = "INSERT INTO Historial_Movimientos (id_pieza, id_usuario, estado_anterior, estado_nuevo, " +
                "ubicacion_anterior, ubicacion_nueva, fecha_movimiento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, movimiento.getPieza().getIdPieza());
            ps.setInt(2, movimiento.getUsuario().getIdUsuario());
            ps.setString(3, movimiento.getEstadoAnterior());
            ps.setString(4, movimiento.getEstadoNuevo());
            ps.setString(5, movimiento.getUbicacionAnterior());
            ps.setString(6, movimiento.getUbicacionNueva());
            ps.setObject(7, fecha);
            ps.executeUpdate();

            try(ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    movimiento.setIdHistorial(claves.getInt(1));
                }
            }
            movimiento.setFechaMovimiento(fecha);
        }
    }
    public void insertar(HistorialMovimiento movimiento) throws SQLException {
        try (Connection conn = conexionBD.getConexion()){
            insertar(conn, movimiento);
        }
    }


    //R - Read(SELECT)
    public List<HistorialMovimiento> listarPorPieza(int idPieza) throws SQLException {
        String sql = "SELECT h.id_historial, h.id_pieza, h.id_usuario, u.nombre, h.estado_anterior, h.estado_nuevo, " +
                "h.ubicacion_anterior, h.ubicacion_nueva, h.fecha_movimiento " +
                "FROM Historial_Movimientos h JOIN Usuarios u ON u.id_usuario = h.id_usuario " +
                "WHERE h.id_pieza = ? " +
                "ORDER BY h.fecha_movimiento DESC, h.id_historial DESC";
        List<HistorialMovimiento> movimientos = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapear(rs));
                }
            }
        }
        return movimientos;
    }

}

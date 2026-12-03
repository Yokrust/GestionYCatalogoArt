package com.example.gestionycatalogoart.dao;
//Correspondiente a Uriel Burrola

import com.example.gestionycatalogoart.modelo.Cliente;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Prestamo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    private final ConexionBD conexionBD;
    private final PiezaDAO piezaDAO;

    public PrestamoDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.piezaDAO = new PiezaDAO(conexionBD);
    }

    private static final String SELECT_PRESTAMO =
            "SELECT pr.id_prestamo, pr.id_pieza, p.nombre_pieza, p.estado AS estado_pieza, " +
                    "p.ubicacion_actual, pr.id_cliente, c.nombre_cliente, c.tipo_cliente, " +
                    "pr.fecha_prestamo, pr.fecha_devolucion_estimada, pr.fecha_devolucion_real, pr.estado_prestamo " +
                    "FROM Prestamos pr " +
                    "JOIN Piezas p ON p.id_pieza = pr.id_pieza " +
                    "JOIN Clientes c ON c.id_cliente = pr.id_cliente ";

    private Prestamo mapear(ResultSet rs) throws SQLException {
        Pieza pieza = new Pieza();
        pieza.setIdPieza(rs.getInt("id_pieza"));
        pieza.setNombrePieza(rs.getString("nombre_pieza"));
        pieza.setEstado(rs.getString("estado_pieza"));
        pieza.setUbicacionActual(rs.getString("ubicacion_actual"));

        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNombreCliente(rs.getString("nombre_cliente"));
        cliente.setTipoCliente(rs.getString("tipo_cliente"));

        Prestamo prestamo = new Prestamo();
        prestamo.setIdPrestamo(rs.getInt("id_prestamo"));
        prestamo.setPieza(pieza);
        prestamo.setCliente(cliente);
        prestamo.setFechaPrestamo(rs.getObject("fecha_prestamo", LocalDate.class));
        prestamo.setFechaDevolucionEstimada(rs.getObject("fecha_devolucion_estimada", LocalDate.class));
        prestamo.setFechaDevolucionReal(rs.getObject("fecha_devolucion_real", LocalDate.class));
        prestamo.setEstadoPrestamo(rs.getString("estado_prestamo"));
        return prestamo;
    }

    // C - Create (INSERT) transaccional: registra préstamo, cambia estado de pieza a "Prestada" y guarda historial
    public void registrarPrestamo(Prestamo prestamo, int idUsuario, String nuevaUbicacion) throws SQLException {
        if (prestamo.getPieza() == null || prestamo.getPieza().getIdPieza() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una pieza válida");
        }
        if (prestamo.getCliente() == null || prestamo.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente válido");
        }
        if (prestamo.getFechaDevolucionEstimada() == null) {
            throw new IllegalArgumentException("La fecha de devolución estimada es obligatoria");
        }

        LocalDate fechaPrestamo = prestamo.getFechaPrestamo() != null
                ? prestamo.getFechaPrestamo()
                : LocalDate.now();
        String estado = (prestamo.getEstadoPrestamo() == null || prestamo.getEstadoPrestamo().trim().isEmpty())
                ? Prestamo.ACTIVO
                : prestamo.getEstadoPrestamo().trim();

        String sql = "INSERT INTO Prestamos (id_pieza, id_cliente, fecha_prestamo, fecha_devolucion_estimada, " +
                "fecha_devolucion_real, estado_prestamo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, prestamo.getPieza().getIdPieza());
                    ps.setInt(2, prestamo.getCliente().getIdCliente());
                    ps.setObject(3, fechaPrestamo);
                    ps.setObject(4, prestamo.getFechaDevolucionEstimada());
                    if (prestamo.getFechaDevolucionReal() == null) {
                        ps.setNull(5, Types.DATE);
                    } else {
                        ps.setObject(5, prestamo.getFechaDevolucionReal());
                    }
                    ps.setString(6, estado);
                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            prestamo.setIdPrestamo(claves.getInt(1));
                        }
                    }
                }

                piezaDAO.cambiarEstado(conn, prestamo.getPieza().getIdPieza(), "Prestada", nuevaUbicacion, idUsuario);
                conn.commit();
                prestamo.setFechaPrestamo(fechaPrestamo);
                prestamo.setEstadoPrestamo(estado);
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                prestamo.setIdPrestamo(0);
                throw e;
            }
        }
    }

    // U - Update transaccional: registra devolución, actualiza pieza y guarda historial
    public void registrarDevolucion(int idPrestamo, LocalDate fechaDevolucionReal,
                                    String nuevoEstadoPieza, String nuevaUbicacion, int idUsuario) throws SQLException {
        LocalDate fechaReal = fechaDevolucionReal != null ? fechaDevolucionReal : LocalDate.now();
        String estadoPiezaFinal = (nuevoEstadoPieza == null || nuevoEstadoPieza.trim().isEmpty())
                ? "En taller"
                : nuevoEstadoPieza.trim();

        String sqlBuscar = "SELECT id_pieza FROM Prestamos WHERE id_prestamo = ? FOR UPDATE";
        String sqlActualizar = "UPDATE Prestamos SET fecha_devolucion_real = ?, estado_prestamo = ? WHERE id_prestamo = ?";

        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                int idPieza;
                try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
                    ps.setInt(1, idPrestamo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el préstamo con id " + idPrestamo);
                        }
                        idPieza = rs.getInt("id_pieza");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlActualizar)) {
                    ps.setObject(1, fechaReal);
                    ps.setString(2, Prestamo.DEVUELTO);
                    ps.setInt(3, idPrestamo);
                    ps.executeUpdate();
                }

                piezaDAO.cambiarEstado(conn, idPieza, estadoPiezaFinal, nuevaUbicacion, idUsuario);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // R - Read (SELECT) todos los préstamos
    public List<Prestamo> listar() throws SQLException {
        String sql = SELECT_PRESTAMO + "ORDER BY pr.fecha_prestamo DESC, pr.id_prestamo DESC";
        List<Prestamo> prestamos = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prestamos.add(mapear(rs));
            }
        }
        return prestamos;
    }

    // R - Read préstamos activos o vencidos
    public List<Prestamo> listarActivos() throws SQLException {
        String sql = SELECT_PRESTAMO +
                "WHERE pr.estado_prestamo IN (?, ?) " +
                "ORDER BY pr.fecha_devolucion_estimada ASC";
        List<Prestamo> prestamos = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Prestamo.ACTIVO);
            ps.setString(2, Prestamo.VENCIDO);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapear(rs));
                }
            }
        }
        return prestamos;
    }

    // R - Read por pieza
    public List<Prestamo> listarPorPieza(int idPieza) throws SQLException {
        String sql = SELECT_PRESTAMO + "WHERE pr.id_pieza = ? ORDER BY pr.fecha_prestamo DESC";
        List<Prestamo> prestamos = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapear(rs));
                }
            }
        }
        return prestamos;
    }

    // R - Read por cliente
    public List<Prestamo> listarPorCliente(int idCliente) throws SQLException {
        String sql = SELECT_PRESTAMO + "WHERE pr.id_cliente = ? ORDER BY pr.fecha_prestamo DESC";
        List<Prestamo> prestamos = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(mapear(rs));
                }
            }
        }
        return prestamos;
    }

    // R - Read por ID
    public Prestamo buscarPorId(int idPrestamo) throws SQLException {
        String sql = SELECT_PRESTAMO + "WHERE pr.id_prestamo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // Marca como vencidos los préstamos activos cuya fecha estimada ya pasó
    public int actualizarVencidos() throws SQLException {
        String sql = "UPDATE Prestamos SET estado_prestamo = ? " +
                "WHERE estado_prestamo = ? AND fecha_devolucion_estimada < CURDATE()";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Prestamo.VENCIDO);
            ps.setString(2, Prestamo.ACTIVO);
            return ps.executeUpdate();
        }
    }

    // U - Update (UPDATE) datos generales de un préstamo
    public void actualizar(Prestamo prestamo) throws SQLException {
        String sql = "UPDATE Prestamos SET id_pieza = ?, id_cliente = ?, fecha_prestamo = ?, " +
                "fecha_devolucion_estimada = ?, fecha_devolucion_real = ?, estado_prestamo = ? " +
                "WHERE id_prestamo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, prestamo.getPieza().getIdPieza());
            ps.setInt(2, prestamo.getCliente().getIdCliente());
            ps.setObject(3, prestamo.getFechaPrestamo());
            ps.setObject(4, prestamo.getFechaDevolucionEstimada());
            if (prestamo.getFechaDevolucionReal() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setObject(5, prestamo.getFechaDevolucionReal());
            }
            ps.setString(6, prestamo.getEstadoPrestamo());
            ps.setInt(7, prestamo.getIdPrestamo());
            ps.executeUpdate();
        }
    }

    // D - Delete (DELETE)
    public void eliminar(int idPrestamo) throws SQLException {
        String sql = "DELETE FROM Prestamos WHERE id_prestamo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }
}

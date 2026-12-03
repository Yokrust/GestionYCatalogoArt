package com.example.gestionycatalogoart.dao;
//Correspondiente a Uriel Burrola

import com.example.gestionycatalogoart.modelo.Cliente;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Venta;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private final ConexionBD conexionBD;
    private final PiezaDAO piezaDAO;

    public VentaDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        this.piezaDAO = new PiezaDAO(conexionBD);
    }

    private static final String SELECT_VENTA =
            "SELECT v.id_venta, v.id_pieza, p.nombre_pieza, p.tipo, p.medidas, " +
                    "v.id_cliente, c.nombre_cliente, c.tipo_cliente, " +
                    "v.fecha_venta, v.precio_venta, v.metodo_pago " +
                    "FROM Ventas v " +
                    "JOIN Piezas p ON p.id_pieza = v.id_pieza " +
                    "JOIN Clientes c ON c.id_cliente = v.id_cliente ";

    private Venta mapear(ResultSet rs) throws SQLException {
        Pieza pieza = new Pieza();
        pieza.setIdPieza(rs.getInt("id_pieza"));
        pieza.setNombrePieza(rs.getString("nombre_pieza"));
        pieza.setTipo(rs.getString("tipo"));
        pieza.setMedidas(rs.getString("medidas"));

        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getInt("id_cliente"));
        cliente.setNombreCliente(rs.getString("nombre_cliente"));
        cliente.setTipoCliente(rs.getString("tipo_cliente"));

        Venta venta = new Venta();
        venta.setIdVenta(rs.getInt("id_venta"));
        venta.setPieza(pieza);
        venta.setCliente(cliente);
        venta.setFechaVenta(rs.getObject("fecha_venta", LocalDateTime.class));
        venta.setPrecioVenta(rs.getDouble("precio_venta"));
        venta.setMetodoPago(rs.getString("metodo_pago"));
        return venta;
    }

    // C - Create (INSERT) transaccional: registra venta, cambia estado de pieza a "Vendida" y guarda historial
    public void registrarVenta(Venta venta, int idUsuario) throws SQLException {
        if (venta.getPieza() == null || venta.getPieza().getIdPieza() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una pieza válida");
        }
        if (venta.getCliente() == null || venta.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente válido");
        }
        if (venta.getPrecioVenta() < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser negativo");
        }
        if (venta.getMetodoPago() == null || venta.getMetodoPago().trim().isEmpty()) {
            throw new IllegalArgumentException("El método de pago es obligatorio");
        }

        LocalDateTime fechaVenta = venta.getFechaVenta() != null
                ? venta.getFechaVenta()
                : LocalDateTime.now();

        String sql = "INSERT INTO Ventas (id_pieza, id_cliente, fecha_venta, precio_venta, metodo_pago) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, venta.getPieza().getIdPieza());
                    ps.setInt(2, venta.getCliente().getIdCliente());
                    ps.setObject(3, fechaVenta);
                    ps.setDouble(4, venta.getPrecioVenta());
                    ps.setString(5, venta.getMetodoPago().trim());
                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            venta.setIdVenta(claves.getInt(1));
                        }
                    }
                }

                piezaDAO.cambiarEstado(conn, venta.getPieza().getIdPieza(), "Vendida", "Vendida", idUsuario);
                conn.commit();
                venta.setFechaVenta(fechaVenta);
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                venta.setIdVenta(0);
                throw e;
            }
        }
    }

    // R - Read (SELECT) todas las ventas
    public List<Venta> listar() throws SQLException {
        String sql = SELECT_VENTA + "ORDER BY v.fecha_venta DESC, v.id_venta DESC";
        List<Venta> ventas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ventas.add(mapear(rs));
            }
        }
        return ventas;
    }

    // R - Read por ID
    public Venta buscarPorId(int idVenta) throws SQLException {
        String sql = SELECT_VENTA + "WHERE v.id_venta = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // R - Read por pieza (id_pieza es UNIQUE en Ventas)
    public Venta buscarPorPieza(int idPieza) throws SQLException {
        String sql = SELECT_VENTA + "WHERE v.id_pieza = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // R - Read por cliente
    public List<Venta> listarPorCliente(int idCliente) throws SQLException {
        String sql = SELECT_VENTA + "WHERE v.id_cliente = ? ORDER BY v.fecha_venta DESC";
        List<Venta> ventas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapear(rs));
                }
            }
        }
        return ventas;
    }

    // R - Read por rango de fechas
    public List<Venta> listarPorRangoFechas(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        String sql = SELECT_VENTA + "WHERE v.fecha_venta BETWEEN ? AND ? ORDER BY v.fecha_venta DESC";
        List<Venta> ventas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, inicio);
            ps.setObject(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapear(rs));
                }
            }
        }
        return ventas;
    }

    // Total de ingresos por ventas
    public double calcularTotalVentas() throws SQLException {
        String sql = "SELECT COALESCE(SUM(precio_venta), 0) AS total FROM Ventas";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0;
    }

    // U - Update (UPDATE)
    public void actualizar(Venta venta) throws SQLException {
        String sql = "UPDATE Ventas SET id_cliente = ?, fecha_venta = ?, precio_venta = ?, metodo_pago = ? " +
                "WHERE id_venta = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, venta.getCliente().getIdCliente());
            ps.setObject(2, venta.getFechaVenta());
            ps.setDouble(3, venta.getPrecioVenta());
            ps.setString(4, venta.getMetodoPago().trim());
            ps.setInt(5, venta.getIdVenta());
            ps.executeUpdate();
        }
    }

    // D - Delete (DELETE)
    public void eliminar(int idVenta) throws SQLException {
        String sql = "DELETE FROM Ventas WHERE id_venta = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.executeUpdate();
        }
    }
}

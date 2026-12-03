package com.example.gestionycatalogoart.dao;
//Correspondiente a Yael Lomas
import com.example.gestionycatalogoart.modelo.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PiezaDAO {
    private final ConexionBD conexionBD;
    private final HistorialDAO historialDAO;

    public PiezaDAO(ConexionBD conexionBD){
        this.conexionBD = conexionBD;
        this.historialDAO = new HistorialDAO(conexionBD);
    }

    private static final String SELECT_PIEZA =
            "SELECT p.id_pieza, p.id_coleccion, c.nombre_coleccion, p.id_tecnica, t.nombre_tecnica, " +
                    "p.nombre_pieza, p.tipo, p.concepto, p.medidas, p.precio, p.estado, p.ubicacion_actual, " +
                    "p.visible_publico, p.fecha_creacion " +
                    "FROM Piezas p " +
                    "LEFT JOIN Colecciones c ON c.id_coleccion = p.id_coleccion " +
                    "JOIN Tecnicas t ON t.id_tecnica = p.id_tecnica ";

    private Pieza mapear(ResultSet rs) throws SQLException {
        Pieza pieza = new Pieza();
        pieza.setIdPieza(rs.getInt("id_pieza"));
        int idColeccion = rs.getInt("id_coleccion");
        if (!rs.wasNull()) {
            Coleccion coleccion = new Coleccion();
            coleccion.setIdColeccion(idColeccion);
            coleccion.setNombreColeccion(rs.getString("nombre_coleccion"));
            pieza.setColeccion(coleccion);

        }

        Tecnica tecnica = new Tecnica();
        tecnica.setIdTecnica(rs.getInt("id_tecnica"));
        tecnica.setNombreTecnica(rs.getString("nombre_tecnica"));
        pieza.setTecnica(tecnica);

        pieza.setNombrePieza(rs.getString("nombre_pieza"));
        pieza.setTipo(rs.getString("tipo"));
        pieza.setConcepto(rs.getString("concepto"));
        pieza.setMedidas(rs.getString("medidas"));
        pieza.setPrecio(rs.getDouble("precio"));
        pieza.setEstado(rs.getString("estado"));
        pieza.setUbicacionActual(rs.getString("ubicacion_actual"));
        pieza.setVisiblePublico(rs.getBoolean("visible_publico"));
        pieza.setFechaCreacion(rs.getObject("fecha_creacion", LocalDate.class));
        return pieza;

    }

    //C - Create(INSERT)
    public void insertar(Pieza pieza, int idUsuario) throws SQLException{
        String sql = "INSERT INTO Piezas (id_coleccion, id_tecnica, nombre_pieza, tipo, concepto, medidas, precio," +
                "estado, ubicacion_actual, visible_publico, fecha_creacion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = conexionBD.getConexion()){
            conn.setAutoCommit(false);
            try {
                try(PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    if (pieza.getColeccion() == null) {
                        ps.setNull(1, Types.INTEGER);
                    } else {
                        ps.setInt(1, pieza.getColeccion().getIdColeccion());
                    }
                    ps.setInt(2, pieza.getTecnica().getIdTecnica());
                    ps.setString(3, pieza.getNombrePieza());
                    ps.setString(4, pieza.getTipo());
                    ps.setString(5, pieza.getConcepto());
                    ps.setString(6, pieza.getMedidas());
                    ps.setDouble(7, pieza.getPrecio());
                    ps.setString(8, pieza.getEstado());
                    ps.setString(9, pieza.getUbicacionActual());
                    ps.setBoolean(10, pieza.isVisiblePublico());
                    if (pieza.getFechaCreacion() == null) {
                        ps.setNull(11, Types.DATE);
                    } else {
                        ps.setObject(11, pieza.getFechaCreacion());
                    }
                    ps.executeUpdate();

                    try(ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            pieza.setIdPieza(claves.getInt(1));
                        }
                    }
                }
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(idUsuario);
                HistorialMovimiento movimiento = new HistorialMovimiento();
                movimiento.setPieza(pieza);
                movimiento.setUsuario(usuario);
                movimiento.setEstadoNuevo(pieza.getEstado());
                movimiento.setUbicacionNueva(pieza.getUbicacionActual());
                historialDAO.insertar(conn, movimiento);

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                pieza.setIdPieza(0);

                throw e;
            }
        }
    }

    //R - Read(SELECT)
    public List<Pieza> listar() throws SQLException{
        String sql = SELECT_PIEZA + "ORDER BY p.nombre_pieza";
        List<Pieza> piezas = new ArrayList<>();
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                piezas.add(mapear(rs));
            }
        }
        return piezas;
    }

    //R - Read(SELECT) Buscar por Id, devuelve la pieza con sus materiales y fotos
    public Pieza buscarPorId(int idPieza) throws SQLException{
        String sql = SELECT_PIEZA + "WHERE p.id_pieza = ?";
        try(Connection conn = conexionBD.getConexion();) {
            Pieza pieza = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPieza);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        pieza = mapear(rs);
                    }
                }
            }
            if (pieza != null) {
                pieza.setMateriales(cargarMateriales(conn, pieza));
                pieza.setFotografias(cargarFotografias(conn, idPieza));
            }
            return pieza;
        }
    }

    private List<PiezaMaterial> cargarMateriales(Connection conn, Pieza pieza) throws SQLException {
        String sql = "SELECT m.id_material, m.nombre_material, m.descripcion_material, pm.cantidad_aprox " +
                "FROM Piezas_Material pm JOIN Materiales m ON m.id_material = pm.id_material " +
                "WHERE pm.id_pieza = ? ORDER BY m.nombre_material";
        List<PiezaMaterial> materiales = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pieza.getIdPieza());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Material material = new Material(
                            rs.getInt("id_material"),
                            rs.getString("nombre_material"),
                            rs.getString("descripcion_material"));
                    materiales.add(new PiezaMaterial(pieza, material, rs.getString("cantidad_aprox")));
                }
            }
        }
        return materiales;
    }


    private List<Fotografia> cargarFotografias(Connection conn, int idPieza) throws SQLException {
        String sql = "SELECT id_fotografia, id_pieza, url_imagen, es_principal FROM Fotografias " +
                "WHERE id_pieza = ? ORDER BY es_principal DESC, id_fotografia";
        List<Fotografia> fotografias = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fotografias.add(new Fotografia(
                            rs.getInt("id_fotografia"),
                            rs.getInt("id_pieza"),
                            rs.getString("url_imagen"),
                            rs.getBoolean("es_principal")));
                }
            }
        }
        return fotografias;
    }

    public static class Filtro {
        public String nombre;
        public String estado;
        public String ubicacion;
        public Coleccion coleccion;
        public Tecnica tecnica;
        public Material material;
        public Double precioMinimo;
        public Double precioMaximo;
        public boolean soloVisibles;
    }

    private boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    //R - Read(SELECT) con filtros
    public List<Pieza> buscar(Filtro filtro) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_PIEZA + "WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        if (tieneTexto(filtro.nombre)) {
            sql.append(" AND p.nombre_pieza LIKE ?");
            parametros.add("%" + filtro.nombre.trim() + "%");
        }
        if (tieneTexto(filtro.ubicacion)) {
            sql.append(" AND p.ubicacion_actual LIKE ?");
            parametros.add("%" + filtro.ubicacion.trim() + "%");
        }
        if (tieneTexto(filtro.estado)) {
            sql.append(" AND p.estado = ?");
            parametros.add(filtro.estado);
        }
        if (filtro.coleccion != null) {
            sql.append(" AND p.id_coleccion = ?");
            parametros.add(filtro.coleccion.getIdColeccion());
        }
        if (filtro.tecnica != null) {
            sql.append(" AND p.id_tecnica = ?");
            parametros.add(filtro.tecnica.getIdTecnica());
        }
        if (filtro.material != null) {
            sql.append(" AND EXISTS (SELECT 1 FROM Piezas_Material pm " +
                    "WHERE pm.id_pieza = p.id_pieza AND pm.id_material = ?)");
            parametros.add(filtro.material.getIdMaterial());
        }
        if (filtro.precioMinimo != null) {
            sql.append(" AND p.precio >= ?");
            parametros.add(filtro.precioMinimo);
        }
        if (filtro.precioMaximo != null) {
            sql.append(" AND p.precio <= ?");
            parametros.add(filtro.precioMaximo);
        }
        if (filtro.soloVisibles) {
            sql.append(" AND p.visible_publico = TRUE");
        }
        sql.append(" ORDER BY p.nombre_pieza");

        List<Pieza> piezas = new ArrayList<>();
        try(Connection conn = conexionBD.getConexion();
            PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    piezas.add(mapear(rs));
                }
            }
        }
        return piezas;
    }

    //R - Read las piezas del catalogo publico
    public List<Pieza> listarPublicas() throws SQLException{
        Filtro filtro = new Filtro();
        filtro.soloVisibles = true;
        return buscar(filtro);
    }

    //U - Update(UPDATE). Solo los datos descriptivos
    public void actualizar(Pieza pieza) throws SQLException{
        String sql = "UPDATE Piezas SET id_coleccion = ?, id_tecnica = ?, nombre_pieza = ?, tipo = ?, concepto = ?, " +
                "medidas = ?, precio = ?, visible_publico = ?, fecha_creacion = ? " +
                "WHERE id_pieza = ?";
            try (Connection conn = conexionBD.getConexion();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                if (pieza.getColeccion() == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, pieza.getColeccion().getIdColeccion());
                }
                ps.setInt(2, pieza.getTecnica().getIdTecnica());
                ps.setString(3, pieza.getNombrePieza());
                ps.setString(4, pieza.getTipo());
                ps.setString(5, pieza.getConcepto());
                ps.setString(6, pieza.getMedidas());
                ps.setDouble(7, pieza.getPrecio());
                ps.setBoolean(8, pieza.isVisiblePublico());
                if (pieza.getFechaCreacion() == null) {
                    ps.setNull(9, Types.DATE);
                } else {
                    ps.setObject(9, pieza.getFechaCreacion());
                }
                ps.setInt(10, pieza.getIdPieza());
                ps.executeUpdate();
            }
        }
    public void cambiarEstado(Connection conn, int idPieza, String nuevoEstado, String nuevaUbicacion, int idUsuario)
            throws SQLException {
        String estadoAnterior;
        String ubicacionAnterior;

        String sqlLeer = "SELECT estado, ubicacion_actual FROM Piezas WHERE id_pieza = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sqlLeer)) {
            ps.setInt(1, idPieza);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No existe la pieza con id " + idPieza);
                }
                estadoAnterior = rs.getString("estado");
                ubicacionAnterior = rs.getString("ubicacion_actual");
            }
        }

        String ubicacionFinal = (nuevaUbicacion == null || nuevaUbicacion.trim().isEmpty())
                ? ubicacionAnterior
                : nuevaUbicacion.trim();

        if (estadoAnterior.equals(nuevoEstado) && ubicacionAnterior.equals(ubicacionFinal)) {
            return;
        }

        String sqlActualizar = "UPDATE Piezas SET estado = ?, ubicacion_actual = ? WHERE id_pieza = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlActualizar)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, ubicacionFinal);
            ps.setInt(3, idPieza);
            ps.executeUpdate();
        }

        Pieza pieza = new Pieza();
        pieza.setIdPieza(idPieza);
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        HistorialMovimiento movimiento = new HistorialMovimiento();
        movimiento.setPieza(pieza);
        movimiento.setUsuario(usuario);
        movimiento.setEstadoAnterior(estadoAnterior);
        movimiento.setEstadoNuevo(nuevoEstado);
        movimiento.setUbicacionAnterior(ubicacionAnterior);
        movimiento.setUbicacionNueva(ubicacionFinal);
        historialDAO.insertar(conn, movimiento);
    }
    public void cambiarEstado(int idPieza, String nuevoEstado, String nuevaUbicacion, int idUsuario)
            throws SQLException {
        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                cambiarEstado(conn, idPieza, nuevoEstado, nuevaUbicacion, idUsuario);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    //Materiales de una pieza

    //R - Read materiales de una pieza
    public List<PiezaMaterial> listarMateriales(int idPieza) throws SQLException{
        Pieza pieza = new Pieza();
        pieza.setIdPieza(idPieza);
        try(Connection conn = conexionBD.getConexion()) {
            return cargarMateriales(conn, pieza);
        }
    }

    public void asignarMaterial(int idPieza, int idMaterial, String cantidadAproximada) throws SQLException{
        String sql = "INSERT INTO Piezas_Material (id_pieza, id_material, cantidad_aprox) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE cantidad_aprox = ?";
        String cantidad = tieneTexto(cantidadAproximada) ? cantidadAproximada.trim() : null;
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            ps.setInt(2, idMaterial);
            ps.setString(3, cantidad);
            ps.setString(4, cantidad);
            ps.executeUpdate();
        }
    }

    //D - Delete(DELETE)
    public void quitarMaterial(int idPieza, int idMaterial) throws SQLException{
        String sql = "DELETE FROM Piezas_Material WHERE id_pieza = ? AND id_material = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            ps.setInt(2, idMaterial);
            ps.executeUpdate();
        }
    }

    //R - Read fotografias de una pieza, empezando por la primera
    public List<Fotografia> listarFotografias(int idPieza) throws SQLException{
        try(Connection conn = conexionBD.getConexion()) {
            return cargarFotografias(conn, idPieza);
        }
    }

    //C - Create(INSERT)
    public void agregarFotografia(Fotografia foto) throws SQLException{
        if(!tieneTexto(foto.getUrlImagen())) {
            throw new IllegalArgumentException("La ruta de la imagen no puede estar vacia");
        }
        String sql = "INSERT INTO Fotografias (id_pieza, url_imagen, es_principal) VALUES (?, ?, ?)";
        try (Connection conn = conexionBD.getConexion()){
            conn.setAutoCommit(false);
            try {
                boolean principal = foto.isEsPrincipal() || cargarFotografias(conn, foto.getIdPieza()).isEmpty();
                if (principal) {
                    quitarPrincipal(conn, foto.getIdPieza());
                }
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, foto.getIdPieza());
                    ps.setString(2, foto.getUrlImagen().trim());
                    ps.setBoolean(3, principal);
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()){
                        if (claves.next()) {
                            foto.setIdFotografia(claves.getInt(1));
                        }
                    }
                }
                conn.commit();
                foto.setEsPrincipal(principal);
                 } catch (SQLException | RuntimeException e){
                conn.rollback();
                throw e;
                }
            }
        }

        //U - Update,  Cambia cual es la foto principal
    public void marcarPrincipal(int idPieza, int idFotografia) throws SQLException {
        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                quitarPrincipal(conn, idPieza);
                if (ponerPrincipal(conn, idPieza, idFotografia) == 0) {
                    throw new SQLException("La fotografia " + idFotografia + " no es de la pieza " + idPieza);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    //D - Delete, Si se quita la principal la foto mas antigua que quede pasa a serlo
    public void quitarFotografia(int idPieza, int idFotografia) throws SQLException {
        String sql = "DELETE FROM Fotografias WHERE id_fotografia = ? AND id_pieza = ?";
        try (Connection conn = conexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idFotografia);
                    ps.setInt(2, idPieza);
                    ps.executeUpdate();
                }
                //cargarFotografias trae la principal primero, si la primera no lo es ya no queda ninguna
                List<Fotografia> restantes = cargarFotografias(conn, idPieza);
                if (!restantes.isEmpty() && !restantes.get(0).isEsPrincipal()) {
                    ponerPrincipal(conn, idPieza, restantes.get(0).getIdFotografia());
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    //Auxiliares de la foto principal
    private void quitarPrincipal(Connection conn, int idPieza) throws SQLException {
        String sql = "UPDATE Fotografias SET es_principal = FALSE WHERE id_pieza = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPieza);
            ps.executeUpdate();
        }
    }

    private int ponerPrincipal(Connection conn, int idPieza, int idFotografia) throws SQLException {
        String sql = "UPDATE Fotografias SET es_principal = TRUE WHERE id_fotografia = ? AND id_pieza = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFotografia);
            ps.setInt(2, idPieza);
            return ps.executeUpdate();
        }
    }
    //Retirar una pieza

    public void archivar(int idPieza, int idUsuario) throws SQLException{
        String sql = "UPDATE Piezas SET visible_publico = FALSE WHERE id_pieza = ?";
        try (Connection conn = conexionBD.getConexion()){
            conn.setAutoCommit(false);
            try {
                cambiarEstado(conn, idPieza, "Archivada", "", idUsuario);
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, idPieza);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e){
                conn.rollback();
                throw e;
            }
        }
    }

    //D - Delete, borra la pieza
    public void eliminar(int idPieza) throws SQLException{
        String sql = "DELETE FROM Piezas WHERE id_pieza = ?";
        try (Connection conn = conexionBD.getConexion();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, idPieza);
            ps.executeUpdate();
        }

    }
}

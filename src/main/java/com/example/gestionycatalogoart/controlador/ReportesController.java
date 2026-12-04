package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.PrestamoDAO;
import com.example.gestionycatalogoart.dao.VentaDAO;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Prestamo;
import com.example.gestionycatalogoart.modelo.Venta;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportesController implements Controller {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;
    @FXML
    private Button btnInventario;
    @FXML
    private Button btnVentas;
    @FXML
    private Button btnVencidos;
    @FXML
    private TableView<InventarioResumen> tblInventario;
    @FXML
    private TableColumn<InventarioResumen, String> colEstado;
    @FXML
    private TableColumn<InventarioResumen, Integer> colCantidad;
    @FXML
    private Label lblVentas;
    @FXML
    private Label lblActivos;
    @FXML
    private Label lblVencidos;

    private PiezaDAO piezaDAO;
    private VentaDAO ventaDAO;
    private PrestamoDAO prestamoDAO;

    @FXML
    public void initialize() {
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colCantidad.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidad()).asObject());

        LocalDate hoy = LocalDate.now();
        dpDesde.setValue(hoy.withDayOfMonth(1));
        dpHasta.setValue(hoy);

        btnInventario.setOnAction(e -> generarReporteInventario());
        btnVentas.setOnAction(e -> generarReporteVentas());
        btnVencidos.setOnAction(e -> generarReporteVencidos());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.piezaDAO = new PiezaDAO(conexion);
        this.ventaDAO = new VentaDAO(conexion);
        this.prestamoDAO = new PrestamoDAO(conexion);

        cargarResumenInicial();
    }

    private void cargarResumenInicial() {
        try {
            prestamoDAO.actualizarVencidos();
            cargarTablaInventario();
            actualizarResumenPeriodo();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los reportes: " + e.getMessage());
        }
    }

    private void generarReporteInventario() {
        if (piezaDAO == null) {
            return;
        }
        try {
            List<InventarioResumen> filas = cargarTablaInventario();
            actualizarResumenPeriodo();

            int total = 0;
            StringBuilder detalle = new StringBuilder();
            for (InventarioResumen fila : filas) {
                total += fila.getCantidad();
                detalle.append(String.format("%-18s : %d%n", fila.getEstado(), fila.getCantidad()));
            }
            detalle.append(String.format("%nTotal de piezas: %d", total));

            mostrarDetalle("Reporte de inventario", "Piezas por estado", detalle.toString());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al generar reporte", e.getMessage());
        }
    }

    private void generarReporteVentas() {
        if (ventaDAO == null || !validarRangoFechas()) {
            return;
        }
        try {
            List<Venta> ventas = obtenerVentasDelPeriodo();
            actualizarResumenPeriodo();

            double total = 0;
            StringBuilder detalle = new StringBuilder();
            if (ventas.isEmpty()) {
                detalle.append("No se registraron ventas en el periodo seleccionado.");
            } else {
                for (Venta v : ventas) {
                    total += v.getPrecioVenta();
                    String fecha = v.getFechaVenta() != null ? FORMATO_FECHA_HORA.format(v.getFechaVenta()) : "—";
                    detalle.append(String.format("%s | %s | %s | $%,.2f (%s)%n",
                            fecha, v.getNombrePieza(), v.getNombreCliente(), v.getPrecioVenta(), v.getMetodoPago()));
                }
                detalle.append(String.format("%nCantidad de ventas: %d%nTotal ingresado: $%,.2f",
                        ventas.size(), total));
            }

            mostrarDetalle("Reporte de ventas", describirPeriodo(), detalle.toString());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al generar reporte de ventas", e.getMessage());
        }
    }

    private void generarReporteVencidos() {
        if (prestamoDAO == null) {
            return;
        }
        try {
            prestamoDAO.actualizarVencidos();
            actualizarResumenPeriodo();

            List<Prestamo> activos = prestamoDAO.listarActivos();
            List<Prestamo> vencidos = new ArrayList<>();
            for (Prestamo p : activos) {
                if (Prestamo.VENCIDO.equals(p.getEstadoPrestamo())) {
                    vencidos.add(p);
                }
            }

            StringBuilder detalle = new StringBuilder();
            if (vencidos.isEmpty()) {
                detalle.append("No hay préstamos vencidos actualmente.");
            } else {
                LocalDate hoy = LocalDate.now();
                for (Prestamo p : vencidos) {
                    long diasAtraso = p.getFechaDevolucionEstimada() != null
                            ? ChronoUnit.DAYS.between(p.getFechaDevolucionEstimada(), hoy)
                            : 0;
                    String fPrestamo = p.getFechaPrestamo() != null ? FORMATO_FECHA.format(p.getFechaPrestamo()) : "—";
                    String fEstimada = p.getFechaDevolucionEstimada() != null ? FORMATO_FECHA.format(p.getFechaDevolucionEstimada()) : "—";
                    detalle.append(String.format("%s | Cliente: %s | Préstamo: %s | Dev. estimada: %s (%d días de atraso)%n",
                            p.getNombrePieza(), p.getNombreCliente(), fPrestamo, fEstimada, Math.max(0, diasAtraso)));
                }
                detalle.append(String.format("%nTotal de préstamos vencidos: %d", vencidos.size()));
            }

            mostrarDetalle("Préstamos vencidos", "Listado actualizado al " + FORMATO_FECHA.format(LocalDate.now()), detalle.toString());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al consultar préstamos vencidos", e.getMessage());
        }
    }

    private List<InventarioResumen> cargarTablaInventario() throws SQLException {
        List<Pieza> piezas = piezaDAO.listar();
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (String estado : Pieza.ESTADOS) {
            conteo.put(estado, 0);
        }
        for (Pieza p : piezas) {
            String estado = (p.getEstado() == null || p.getEstado().trim().isEmpty()) ? "Sin estado" : p.getEstado().trim();
            conteo.put(estado, conteo.getOrDefault(estado, 0) + 1);
        }

        List<InventarioResumen> filas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : conteo.entrySet()) {
            filas.add(new InventarioResumen(entry.getKey(), entry.getValue()));
        }
        tblInventario.setItems(FXCollections.observableArrayList(filas));
        return filas;
    }

    private void actualizarResumenPeriodo() throws SQLException {
        List<Venta> ventas = obtenerVentasDelPeriodo();
        double totalVentas = 0;
        for (Venta v : ventas) {
            totalVentas += v.getPrecioVenta();
        }
        lblVentas.setText(String.valueOf(ventas.size()));
        lblVentas.setTooltip(new Tooltip(String.format("Total: $%,.2f", totalVentas)));

        List<Prestamo> activosOVencidos = prestamoDAO.listarActivos();
        int activos = 0;
        int vencidos = 0;
        for (Prestamo p : activosOVencidos) {
            if (Prestamo.VENCIDO.equals(p.getEstadoPrestamo())) {
                vencidos++;
            } else {
                activos++;
            }
        }
        lblActivos.setText(String.valueOf(activos));
        lblVencidos.setText(String.valueOf(vencidos));
    }

    private List<Venta> obtenerVentasDelPeriodo() throws SQLException {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        if (desde == null && hasta == null) {
            return ventaDAO.listar();
        }
        LocalDate inicioFecha = desde != null ? desde : LocalDate.of(1900, 1, 1);
        LocalDate finFecha = hasta != null ? hasta : LocalDate.now();
        LocalDateTime inicio = inicioFecha.atStartOfDay();
        LocalDateTime fin = finFecha.atTime(LocalTime.MAX);
        return ventaDAO.listarPorRangoFechas(inicio, fin);
    }

    private boolean validarRangoFechas() {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Rango de fechas inválido",
                    "La fecha 'Hasta' no puede ser anterior a la fecha 'Desde'.");
            dpHasta.requestFocus();
            return false;
        }
        return true;
    }

    private String describirPeriodo() {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        if (desde != null && hasta != null) {
            return "Del " + FORMATO_FECHA.format(desde) + " al " + FORMATO_FECHA.format(hasta);
        }
        if (desde != null) {
            return "Desde el " + FORMATO_FECHA.format(desde);
        }
        if (hasta != null) {
            return "Hasta el " + FORMATO_FECHA.format(hasta);
        }
        return "Histórico completo";
    }

    private void mostrarDetalle(String titulo, String encabezado, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);

        TextArea area = new TextArea(contenido);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefWidth(520);
        area.setPrefHeight(260);
        alerta.getDialogPane().setContent(area);

        if (tblInventario != null && tblInventario.getScene() != null) {
            alerta.initOwner(tblInventario.getScene().getWindow());
        }
        alerta.showAndWait();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (tblInventario != null && tblInventario.getScene() != null) {
            alerta.initOwner(tblInventario.getScene().getWindow());
        }
        alerta.showAndWait();
    }

    public static class InventarioResumen {
        private final String estado;
        private final int cantidad;

        public InventarioResumen(String estado, int cantidad) {
            this.estado = estado;
            this.cantidad = cantidad;
        }

        public String getEstado() {
            return estado;
        }

        public int getCantidad() {
            return cantidad;
        }
    }
}

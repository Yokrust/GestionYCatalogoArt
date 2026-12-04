package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ClienteDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.dao.VentaDAO;
import com.example.gestionycatalogoart.modelo.Cliente;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Usuario;
import com.example.gestionycatalogoart.modelo.Venta;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class VentasController implements Controller {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private ComboBox<Pieza> cmbPieza;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField txtPrecio;
    @FXML
    private ComboBox<String> cmbMetodo;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private TableView<Venta> tblVentas;
    @FXML
    private TableColumn<Venta, LocalDateTime> colFecha;
    @FXML
    private TableColumn<Venta, String> colPieza;
    @FXML
    private TableColumn<Venta, String> colCliente;
    @FXML
    private TableColumn<Venta, Double> colPrecio;
    @FXML
    private TableColumn<Venta, String> colPago;

    private VentaDAO ventaDAO;
    private PiezaDAO piezaDAO;
    private ClienteDAO clienteDAO;
    private UsuarioDAO usuarioDAO;

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaVenta"));
        colPieza.setCellValueFactory(new PropertyValueFactory<>("nombrePieza"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colPago.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));

        colFecha.setCellFactory(col -> new TableCell<Venta, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(FORMATO_FECHA_HORA.format(item));
                }
            }
        });

        colPrecio.setCellFactory(col -> new TableCell<Venta, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%,.2f", item));
                }
            }
        });

        cmbMetodo.setItems(FXCollections.observableArrayList(
                "Efectivo", "Tarjeta", "Transferencia", "Otro"
        ));
        dpFecha.setValue(LocalDate.now());

        cmbPieza.getSelectionModel().selectedItemProperty().addListener((obs, anterior, pieza) -> {
            if (pieza != null) {
                txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", pieza.getPrecio()));
            }
        });

        btnRegistrar.setOnAction(e -> registrarVenta());
        btnLimpiar.setOnAction(e -> limpiarFormulario());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.ventaDAO = new VentaDAO(conexion);
        this.piezaDAO = new PiezaDAO(conexion);
        this.clienteDAO = new ClienteDAO(conexion);
        this.usuarioDAO = new UsuarioDAO(conexion);

        cargarDatos();
    }

    public void cargarDatos() {
        if (ventaDAO == null) {
            return;
        }
        try {
            cargarPiezasDisponibles();
            cargarClientes();
            cargarTablaVentas();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los datos de ventas: " + e.getMessage());
        }
    }

    private void cargarPiezasDisponibles() throws SQLException {
        List<Pieza> disponibles = piezaDAO.listar().stream()
                .filter(p -> !"Vendida".equals(p.getEstado())
                        && !"Prestada".equals(p.getEstado())
                        && !"Archivada".equals(p.getEstado()))
                .collect(Collectors.toList());
        cmbPieza.setItems(FXCollections.observableArrayList(disponibles));
    }

    private void cargarClientes() throws SQLException {
        cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.listar()));
    }

    private void cargarTablaVentas() throws SQLException {
        tblVentas.setItems(FXCollections.observableArrayList(ventaDAO.listar()));
    }

    private void registrarVenta() {
        if (ventaDAO == null) {
            return;
        }

        Pieza pieza = cmbPieza.getValue();
        Cliente cliente = cmbCliente.getValue();
        LocalDate fechaSeleccionada = dpFecha.getValue();
        String textoPrecio = txtPrecio.getText() == null ? "" : txtPrecio.getText().trim();
        String metodoPago = cmbMetodo.getValue();

        if (pieza == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona una pieza para vender.");
            cmbPieza.requestFocus();
            return;
        }
        if (cliente == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un cliente.");
            cmbCliente.requestFocus();
            return;
        }
        if (fechaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona la fecha de venta.");
            dpFecha.requestFocus();
            return;
        }
        if (textoPrecio.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Ingresa el precio de venta.");
            txtPrecio.requestFocus();
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(textoPrecio.replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Ingresa un precio numérico válido.");
            txtPrecio.requestFocus();
            return;
        }

        if (precio < 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "El precio de venta no puede ser negativo.");
            txtPrecio.requestFocus();
            return;
        }
        if (metodoPago == null || metodoPago.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un método de pago.");
            cmbMetodo.requestFocus();
            return;
        }

        try {
            int idUsuario = obtenerIdUsuarioActivo();
            if (idUsuario <= 0) {
                mostrarAlerta(Alert.AlertType.ERROR, "Usuario requerido",
                        "No hay usuarios registrados en la tabla Usuarios para guardar el historial de movimientos.");
                return;
            }

            LocalDateTime fechaVenta = fechaSeleccionada.equals(LocalDate.now())
                    ? LocalDateTime.now()
                    : fechaSeleccionada.atTime(LocalTime.now());

            Venta venta = new Venta();
            venta.setPieza(pieza);
            venta.setCliente(cliente);
            venta.setFechaVenta(fechaVenta);
            venta.setPrecioVenta(precio);
            venta.setMetodoPago(metodoPago);

            ventaDAO.registrarVenta(venta, idUsuario);

            limpiarFormulario();
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Venta registrada",
                    "La venta de \"" + pieza.getNombrePieza() + "\" se registró correctamente.");
        } catch (SQLException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar venta", e.getMessage());
        }
    }

    private void limpiarFormulario() {
        cmbPieza.getSelectionModel().clearSelection();
        cmbCliente.getSelectionModel().clearSelection();
        dpFecha.setValue(LocalDate.now());
        txtPrecio.clear();
        cmbMetodo.getSelectionModel().clearSelection();
    }

    private int obtenerIdUsuarioActivo() throws SQLException {
        List<Usuario> usuarios = usuarioDAO.listar();
        for (Usuario u : usuarios) {
            if (u.isActivo()) {
                return u.getIdUsuario();
            }
        }
        return usuarios.isEmpty() ? -1 : usuarios.get(0).getIdUsuario();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        if (tblVentas != null && tblVentas.getScene() != null) {
            alerta.initOwner(tblVentas.getScene().getWindow());
        }
        alerta.showAndWait();
    }
}

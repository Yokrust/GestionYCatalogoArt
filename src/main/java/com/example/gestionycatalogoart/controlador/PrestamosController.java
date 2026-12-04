package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ClienteDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.PrestamoDAO;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Cliente;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Prestamo;
import com.example.gestionycatalogoart.modelo.Usuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PrestamosController implements Controller {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private ComboBox<Pieza> cmbPieza;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private DatePicker dpFechaPrestamo;
    @FXML
    private DatePicker dpDevolucion;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnDevolucion;
    @FXML
    private TableView<Prestamo> tblPrestamos;
    @FXML
    private TableColumn<Prestamo, String> colPieza;
    @FXML
    private TableColumn<Prestamo, String> colCliente;
    @FXML
    private TableColumn<Prestamo, LocalDate> colPrestamo;
    @FXML
    private TableColumn<Prestamo, LocalDate> colEstimada;
    @FXML
    private TableColumn<Prestamo, LocalDate> colReal;
    @FXML
    private TableColumn<Prestamo, String> colEstado;

    private PrestamoDAO prestamoDAO;
    private PiezaDAO piezaDAO;
    private ClienteDAO clienteDAO;
    private UsuarioDAO usuarioDAO;

    @FXML
    public void initialize() {
        colPieza.setCellValueFactory(new PropertyValueFactory<>("nombrePieza"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colPrestamo.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));
        colEstimada.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucionEstimada"));
        colReal.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucionReal"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoPrestamo"));

        configurarColumnaFecha(colPrestamo);
        configurarColumnaFecha(colEstimada);
        configurarColumnaFecha(colReal);

        dpFechaPrestamo.setValue(LocalDate.now());
        btnDevolucion.setDisable(true);

        tblPrestamos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            boolean puedeDevolver = seleccionado != null && !Prestamo.DEVUELTO.equals(seleccionado.getEstadoPrestamo());
            btnDevolucion.setDisable(!puedeDevolver);
        });

        btnRegistrar.setOnAction(e -> registrarPrestamo());
        btnDevolucion.setOnAction(e -> registrarDevolucion());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.prestamoDAO = new PrestamoDAO(conexion);
        this.piezaDAO = new PiezaDAO(conexion);
        this.clienteDAO = new ClienteDAO(conexion);
        this.usuarioDAO = new UsuarioDAO(conexion);

        cargarDatos();
    }

    public void cargarDatos() {
        if (prestamoDAO == null) {
            return;
        }
        try {
            prestamoDAO.actualizarVencidos();
            cargarPiezasDisponibles();
            cargarClientes();
            cargarTablaPrestamos();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar los datos de préstamos: " + e.getMessage());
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

    private void cargarTablaPrestamos() throws SQLException {
        tblPrestamos.setItems(FXCollections.observableArrayList(prestamoDAO.listar()));
    }

    private void registrarPrestamo() {
        if (prestamoDAO == null) {
            return;
        }

        Pieza pieza = cmbPieza.getValue();
        Cliente cliente = cmbCliente.getValue();
        LocalDate fechaPrestamo = dpFechaPrestamo.getValue();
        LocalDate fechaEstimada = dpDevolucion.getValue();

        if (pieza == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona una pieza para el préstamo.");
            cmbPieza.requestFocus();
            return;
        }
        if (cliente == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona un cliente para el préstamo.");
            cmbCliente.requestFocus();
            return;
        }
        if (fechaPrestamo == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona la fecha de préstamo.");
            dpFechaPrestamo.requestFocus();
            return;
        }
        if (fechaEstimada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Selecciona la fecha de devolución estimada.");
            dpDevolucion.requestFocus();
            return;
        }
        if (fechaEstimada.isBefore(fechaPrestamo)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                    "La fecha de devolución estimada no puede ser anterior a la fecha de préstamo.");
            dpDevolucion.requestFocus();
            return;
        }

        try {
            int idUsuario = obtenerIdUsuarioActivo();
            if (idUsuario <= 0) {
                mostrarAlerta(Alert.AlertType.ERROR, "Usuario requerido",
                        "No hay usuarios registrados en la tabla Usuarios para guardar el historial de movimientos.");
                return;
            }

            Prestamo prestamo = new Prestamo();
            prestamo.setPieza(pieza);
            prestamo.setCliente(cliente);
            prestamo.setFechaPrestamo(fechaPrestamo);
            prestamo.setFechaDevolucionEstimada(fechaEstimada);
            prestamo.setEstadoPrestamo(fechaEstimada.isBefore(LocalDate.now()) ? Prestamo.VENCIDO : Prestamo.ACTIVO);

            String nuevaUbicacion = "Préstamo - " + cliente.getNombreCliente();
            prestamoDAO.registrarPrestamo(prestamo, idUsuario, nuevaUbicacion);

            limpiarFormulario();
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Préstamo registrado",
                    "El préstamo de \"" + pieza.getNombrePieza() + "\" se registró correctamente.");
        } catch (SQLException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar préstamo", e.getMessage());
        }
    }

    private void registrarDevolucion() {
        if (prestamoDAO == null) {
            return;
        }

        Prestamo seleccionado = tblPrestamos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona un préstamo de la tabla para registrar su devolución.");
            return;
        }
        if (Prestamo.DEVUELTO.equals(seleccionado.getEstadoPrestamo())) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Préstamo devuelto",
                    "Este préstamo ya fue marcado como devuelto.");
            return;
        }

        List<String> estadosRetorno = List.of("En taller", "En exhibición", "En reparación");
        ChoiceDialog<String> dialogo = new ChoiceDialog<>("En taller", estadosRetorno);
        dialogo.setTitle("Registrar devolución");
        dialogo.setHeaderText("Devolución de: " + seleccionado.getNombrePieza());
        dialogo.setContentText("Nuevo estado de la pieza:");
        Stage stage = obtenerStage();
        if (stage != null) {
            dialogo.initOwner(stage);
        }

        Optional<String> resultado = dialogo.showAndWait();
        if (!resultado.isPresent()) {
            return;
        }

        String nuevoEstadoPieza = resultado.get();
        try {
            int idUsuario = obtenerIdUsuarioActivo();
            if (idUsuario <= 0) {
                mostrarAlerta(Alert.AlertType.ERROR, "Usuario requerido",
                        "No hay usuarios registrados en la tabla Usuarios para guardar el historial de movimientos.");
                return;
            }

            prestamoDAO.registrarDevolucion(
                    seleccionado.getIdPrestamo(),
                    LocalDate.now(),
                    nuevoEstadoPieza,
                    nuevoEstadoPieza,
                    idUsuario
            );

            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Devolución registrada",
                    "La devolución de \"" + seleccionado.getNombrePieza() + "\" se registró correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar devolución", e.getMessage());
        }
    }

    private void limpiarFormulario() {
        cmbPieza.getSelectionModel().clearSelection();
        cmbCliente.getSelectionModel().clearSelection();
        dpFechaPrestamo.setValue(LocalDate.now());
        dpDevolucion.setValue(null);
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

    private void configurarColumnaFecha(TableColumn<Prestamo, LocalDate> columna) {
        columna.setCellFactory(col -> new TableCell<Prestamo, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(empty ? null : "—");
                } else {
                    setText(FORMATO_FECHA.format(item));
                }
            }
        });
    }

    private Stage obtenerStage() {
        if (tblPrestamos != null && tblPrestamos.getScene() != null) {
            return (Stage) tblPrestamos.getScene().getWindow();
        }
        return null;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Stage stage = obtenerStage();
        if (stage != null) {
            alerta.initOwner(stage);
        }
        alerta.showAndWait();
    }
}

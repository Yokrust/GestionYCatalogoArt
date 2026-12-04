package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ClienteDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.modelo.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ClientesController implements Controller {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTipo;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private ClienteDAO clienteDAO;
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private Cliente clienteSeleccionado;

    @FXML
    public void initialize() {
        configurarComboYTabla();
        configurarEventos();
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.clienteDAO = new ClienteDAO(conexion);
        cargarClientes();
    }

    private void configurarComboYTabla() {
        cmbTipo.setItems(FXCollections.observableArrayList(Cliente.TIPOS));
        cmbTipo.setValue("Cliente");

        colNombre.setCellValueFactory(new PropertyValueFactory<Cliente, String>("nombreCliente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<Cliente, String>("tipoCliente"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<Cliente, String>("telefonoCliente"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<Cliente, String>("correoCliente"));

        tblClientes.setItems(listaClientes);
    }

    private void configurarEventos() {
        tblClientes.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, actual) -> seleccionarCliente(actual)
        );

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> buscarClientes(texto));

        btnGuardar.setOnAction(e -> guardarCliente());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        txtNombre.setOnAction(e -> txtTelefono.requestFocus());
        txtTelefono.setOnAction(e -> txtCorreo.requestFocus());
        txtCorreo.setOnAction(e -> guardarCliente());
    }

    public void cargarClientes() {
        if (clienteDAO == null) return;
        try {
            listaClientes.setAll(clienteDAO.listar());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    private void buscarClientes(String texto) {
        if (clienteDAO == null) return;
        try {
            if (esVacio(texto)) {
                listaClientes.setAll(clienteDAO.listar());
            } else {
                listaClientes.setAll(clienteDAO.buscarPorNombre(texto));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la búsqueda", e.getMessage());
        }
    }

    private void seleccionarCliente(Cliente cliente) {
        this.clienteSeleccionado = cliente;
        if (cliente == null) {
            return;
        }
        txtNombre.setText(cliente.getNombreCliente());
        cmbTipo.setValue(cliente.getTipoCliente());
        txtTelefono.setText(cliente.getTelefonoCliente() != null ? cliente.getTelefonoCliente() : "");
        txtCorreo.setText(cliente.getCorreoCliente() != null ? cliente.getCorreoCliente() : "");
    }

    private void guardarCliente() {
        if (clienteDAO == null) return;

        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String tipo = cmbTipo.getValue();
        String telefono = txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";
        String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre del cliente.");
            txtNombre.requestFocus();
            return;
        }

        if (esVacio(tipo)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Selecciona el tipo de cliente.");
            cmbTipo.requestFocus();
            return;
        }

        try {
            if (clienteSeleccionado == null) {
                Cliente nuevo = new Cliente();
                nuevo.setNombreCliente(nombre);
                nuevo.setTipoCliente(tipo);
                nuevo.setTelefonoCliente(telefono);
                nuevo.setCorreoCliente(correo);
                clienteDAO.insertar(nuevo);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente registrado",
                        "El cliente se guardó correctamente.");
            } else {
                clienteSeleccionado.setNombreCliente(nombre);
                clienteSeleccionado.setTipoCliente(tipo);
                clienteSeleccionado.setTelefonoCliente(telefono);
                clienteSeleccionado.setCorreoCliente(correo);
                clienteDAO.actualizar(clienteSeleccionado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente actualizado",
                        "Los datos del cliente se actualizaron correctamente.");
            }

            limpiarFormulario();
            buscarClientes(txtBuscar.getText());
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Correo duplicado",
                    "Ya existe otro cliente registrado con ese correo electrónico.");
            txtCorreo.requestFocus();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo guardar el cliente: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        clienteSeleccionado = null;
        tblClientes.getSelectionModel().clearSelection();
        txtNombre.clear();
        cmbTipo.setValue("Cliente");
        txtTelefono.clear();
        txtCorreo.clear();
        txtNombre.requestFocus();
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (btnGuardar != null && btnGuardar.getScene() != null) {
            alert.initOwner(btnGuardar.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
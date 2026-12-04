package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ColaboradoresController implements Controller {

    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRol;
    @FXML private Button btnGuardar;
    @FXML private Button btnDesactivar;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Usuario> tblColaboradores;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colUsuario;
    @FXML private TableColumn<Usuario, String> colRol;
    @FXML private TableColumn<Usuario, String> colActivo;

    private UsuarioDAO usuarioDAO;
    private final ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    private Usuario usuarioSeleccionado;

    @FXML
    public void initialize() {
        configurarComboYTabla();
        configurarEventos();
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.usuarioDAO = new UsuarioDAO(conexion);
        cargarColaboradores();
    }

    private void configurarComboYTabla() {
        cmbRol.setItems(FXCollections.observableArrayList(Usuario.ROLES));
        cmbRol.setValue(Usuario.COLABORADOR);

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        colActivo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isActivo() ? "Sí" : "No")
        );

        tblColaboradores.setItems(listaUsuarios);
        btnDesactivar.setDisable(true);
    }

    private void configurarEventos() {
        tblColaboradores.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, actual) -> seleccionarColaborador(actual)
        );

        btnGuardar.setOnAction(e -> guardarColaborador());
        btnDesactivar.setOnAction(e -> cambiarEstadoActivo());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        txtNombre.setOnAction(e -> txtUsuario.requestFocus());
        txtUsuario.setOnAction(e -> txtPassword.requestFocus());
        txtPassword.setOnAction(e -> guardarColaborador());
    }

    public void cargarColaboradores() {
        if (usuarioDAO == null) return;
        try {
            listaUsuarios.setAll(usuarioDAO.listar());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar colaboradores", e.getMessage());
        }
    }

    private void seleccionarColaborador(Usuario usuario) {
        this.usuarioSeleccionado = usuario;
        if (usuario == null) {
            btnDesactivar.setDisable(true);
            btnDesactivar.setText("Desactivar");
            return;
        }
        txtNombre.setText(usuario.getNombre());
        txtUsuario.setText(usuario.getUsername());
        txtPassword.clear();
        txtPassword.setPromptText("Dejar vacío para mantener");
        cmbRol.setValue(usuario.getRol());

        btnDesactivar.setDisable(false);
        btnDesactivar.setText(usuario.isActivo() ? "Desactivar" : "Activar");
    }

    private void guardarColaborador() {
        if (usuarioDAO == null) return;

        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String username = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String password = txtPassword.getText() != null ? txtPassword.getText().trim() : "";
        String rol = cmbRol.getValue();

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre del colaborador.");
            txtNombre.requestFocus();
            return;
        }
        if (username.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre de usuario.");
            txtUsuario.requestFocus();
            return;
        }
        if (esVacio(rol)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Selecciona el rol.");
            cmbRol.requestFocus();
            return;
        }

        try {
            if (usuarioSeleccionado == null) {
                if (password.isEmpty()) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa una contraseña para el nuevo colaborador.");
                    txtPassword.requestFocus();
                    return;
                }
                Usuario nuevo = new Usuario();
                nuevo.setNombre(nombre);
                nuevo.setUsername(username);
                nuevo.setRol(rol);
                nuevo.setActivo(true);
                usuarioDAO.insertar(nuevo, password);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Colaborador registrado",
                        "El colaborador se guardó correctamente.");
            } else {
                usuarioSeleccionado.setNombre(nombre);
                usuarioSeleccionado.setUsername(username);
                usuarioSeleccionado.setRol(rol);
                usuarioDAO.actualizar(usuarioSeleccionado);

                if (!password.isEmpty()) {
                    usuarioDAO.cambiarPassword(usuarioSeleccionado.getIdUsuario(), password);
                }
                mostrarAlerta(Alert.AlertType.INFORMATION, "Colaborador actualizado",
                        "Los datos del colaborador se actualizaron correctamente.");
            }

            limpiarFormulario();
            cargarColaboradores();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Usuario duplicado",
                    "Ya existe otro colaborador con ese nombre de usuario.");
            txtUsuario.requestFocus();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo guardar el colaborador: " + e.getMessage());
        }
    }

    private void cambiarEstadoActivo() {
        if (usuarioDAO == null || usuarioSeleccionado == null) return;

        boolean nuevoEstado = !usuarioSeleccionado.isActivo();
        usuarioSeleccionado.setActivo(nuevoEstado);
        try {
            usuarioDAO.actualizar(usuarioSeleccionado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado",
                    "El colaborador ahora está " + (nuevoEstado ? "activo." : "inactivo."));
            limpiarFormulario();
            cargarColaboradores();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar estado", e.getMessage());
        }
    }

    private void limpiarFormulario() {
        usuarioSeleccionado = null;
        tblColaboradores.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtUsuario.clear();
        txtPassword.clear();
        txtPassword.setPromptText("");
        cmbRol.setValue(Usuario.COLABORADOR);
        btnDesactivar.setDisable(true);
        btnDesactivar.setText("Desactivar");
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
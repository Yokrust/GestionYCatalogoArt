package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Usuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class CambiarEstadoController implements Controller {

    @FXML private Label lblPieza;
    @FXML private Label lblEstadoActual;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtUbicacion;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private PiezaDAO piezaDAO;
    private UsuarioDAO usuarioDAO;

    private Pieza pieza;
    private Usuario usuarioActual;
    private Runnable onGuardado;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(Pieza.ESTADOS));
        btnGuardar.setOnAction(e -> guardar());
        btnCancelar.setOnAction(e -> cerrar());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.piezaDAO = new PiezaDAO(conexion);
        this.usuarioDAO = new UsuarioDAO(conexion);
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
        if (pieza != null) {
            lblPieza.setText(pieza.getIdPieza() + " - " + pieza.getNombrePieza());
            lblEstadoActual.setText(pieza.getEstado());
            cmbEstado.setValue(pieza.getEstado());
            txtUbicacion.setText(pieza.getUbicacionActual() != null ? pieza.getUbicacionActual() : "");
        }
    }

    public void setUsuario(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public void setOnGuardado(Runnable onGuardado) {
        this.onGuardado = onGuardado;
    }

    private void guardar() {
        if (piezaDAO == null || pieza == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No hay una pieza seleccionada o falta conexión.");
            return;
        }

        String nuevoEstado = cmbEstado.getValue();
        String nuevaUbicacion = txtUbicacion.getText() != null ? txtUbicacion.getText().trim() : "";

        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido", "Selecciona el nuevo estado de la pieza.");
            cmbEstado.requestFocus();
            return;
        }

        if (nuevaUbicacion.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido", "Ingresa la nueva ubicación de la pieza.");
            txtUbicacion.requestFocus();
            return;
        }

        try {
            int idUsuario = obtenerIdUsuarioActivo();
            piezaDAO.cambiarEstado(pieza.getIdPieza(), nuevoEstado, nuevaUbicacion, idUsuario);

            pieza.setEstado(nuevoEstado);
            pieza.setUbicacionActual(nuevaUbicacion);

            if (onGuardado != null) {
                onGuardado.run();
            }
            cerrar();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo cambiar el estado de la pieza: " + e.getMessage());
        }
    }

    private int obtenerIdUsuarioActivo() throws SQLException {
        if (usuarioActual != null && usuarioActual.getIdUsuario() > 0) {
            return usuarioActual.getIdUsuario();
        }
        if (usuarioDAO != null) {
            List<Usuario> usuarios = usuarioDAO.listar();
            for (Usuario u : usuarios) {
                if (u.isActivo()) {
                    return u.getIdUsuario();
                }
            }
            if (!usuarios.isEmpty()) {
                return usuarios.get(0).getIdUsuario();
            }
        }
        return 1;
    }

    private void cerrar() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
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
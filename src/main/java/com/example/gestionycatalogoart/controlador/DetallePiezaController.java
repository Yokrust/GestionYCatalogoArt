package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.HistorialDAO;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Fotografia;
import com.example.gestionycatalogoart.modelo.HistorialMovimiento;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.PiezaMaterial;
import com.example.gestionycatalogoart.modelo.Usuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DetallePiezaController implements Controller {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Label lblTitulo;
    @FXML private ImageView imgFoto;
    @FXML private Label lblTipo;
    @FXML private Label lblColeccion;
    @FXML private Label lblTecnica;
    @FXML private Label lblMedidas;
    @FXML private Label lblCreacion;
    @FXML private Label lblMateriales;
    @FXML private Label lblEstado;
    @FXML private Label lblUbicacion;
    @FXML private Label lblPrecio;
    @FXML private CheckBox chkVisible;
    @FXML private Label lblConcepto;

    @FXML private TableView<HistorialMovimiento> tblHistorial;
    @FXML private TableColumn<HistorialMovimiento, LocalDateTime> colFecha;
    @FXML private TableColumn<HistorialMovimiento, String> colAnterior;
    @FXML private TableColumn<HistorialMovimiento, String> colNuevo;
    @FXML private TableColumn<HistorialMovimiento, String> colUbicacion;
    @FXML private TableColumn<HistorialMovimiento, String> colUsuario;

    @FXML private Button btnEditar;
    @FXML private Button btnCambiarEstado;
    @FXML private Button btnArchivar;
    @FXML private Button btnEliminar;
    @FXML private Button btnCerrar;

    private ConexionBD conexion;
    private PiezaDAO piezaDAO;
    private HistorialDAO historialDAO;
    private UsuarioDAO usuarioDAO;

    private Pieza pieza;

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaMovimiento"));
        colAnterior.setCellValueFactory(new PropertyValueFactory<>("estadoAnterior"));
        colNuevo.setCellValueFactory(new PropertyValueFactory<>("estadoNuevo"));
        colUbicacion.setCellValueFactory(new PropertyValueFactory<>("ubicacionNueva"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));

        colFecha.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : FORMATO_FECHA_HORA.format(item));
            }
        });

        btnEditar.setOnAction(e -> abrirEditar());
        btnCambiarEstado.setOnAction(e -> abrirCambiarEstado());
        btnArchivar.setOnAction(e -> archivarPieza());
        btnEliminar.setOnAction(e -> eliminarPieza());
        btnCerrar.setOnAction(e -> cerrar());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.conexion = conexion;
        this.piezaDAO = new PiezaDAO(conexion);
        this.historialDAO = new HistorialDAO(conexion);
        this.usuarioDAO = new UsuarioDAO(conexion);

        if (this.pieza != null) {
            recargarPieza();
        }
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
        if (piezaDAO != null && pieza != null) {
            recargarPieza();
        } else if (pieza != null) {
            mostrarDatosPieza(pieza);
        }
    }

    private void recargarPieza() {
        if (piezaDAO == null || pieza == null) return;
        try {
            Pieza completa = piezaDAO.buscarPorId(pieza.getIdPieza());
            if (completa != null) {
                this.pieza = completa;
            }
            mostrarDatosPieza(this.pieza);
            cargarHistorial();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cargar el detalle de la pieza: " + e.getMessage());
        }
    }

    private void mostrarDatosPieza(Pieza p) {
        lblTitulo.setText(valorODefault(p.getNombrePieza()));
        lblTipo.setText(valorODefault(p.getTipo()));
        lblColeccion.setText(valorODefault(p.getNombreColeccion()));
        lblTecnica.setText(valorODefault(p.getNombreTecnica()));
        lblMedidas.setText(valorODefault(p.getMedidas()));
        lblCreacion.setText(p.getFechaCreacion() != null ? FORMATO_FECHA.format(p.getFechaCreacion()) : "—");
        lblEstado.setText(valorODefault(p.getEstado()));
        lblUbicacion.setText(valorODefault(p.getUbicacionActual()));
        lblPrecio.setText(String.format("$%,.2f", p.getPrecio()));
        chkVisible.setSelected(p.isVisiblePublico());
        lblConcepto.setText(valorODefault(p.getConcepto()));

        if (p.getMateriales() != null && !p.getMateriales().isEmpty()) {
            String mats = p.getMateriales().stream()
                    .map(PiezaMaterial::toString)
                    .collect(Collectors.joining(", "));
            lblMateriales.setText(mats);
        } else {
            lblMateriales.setText("—");
        }

        cargarFotoPrincipal(p.getFotografias());
        btnArchivar.setDisable("Archivada".equalsIgnoreCase(p.getEstado()));
    }

    private void cargarFotoPrincipal(List<Fotografia> fotos) {
        imgFoto.setImage(null);
        if (fotos == null || fotos.isEmpty()) return;

        String ruta = fotos.get(0).getUrlImagen();
        if (ruta == null || ruta.trim().isEmpty()) return;

        String rutaLimpia = ruta.trim();
        String uri = (rutaLimpia.startsWith("http://")
                || rutaLimpia.startsWith("https://")
                || rutaLimpia.startsWith("file:"))
                ? rutaLimpia
                : new File(rutaLimpia).toURI().toString();

        Image img = new Image(uri, 178, 168, true, true, false);
        if (!img.isError()) {
            imgFoto.setImage(img);
        }
    }

    private void cargarHistorial() throws SQLException {
        if (historialDAO == null || pieza == null) return;
        tblHistorial.getItems().setAll(historialDAO.listarPorPieza(pieza.getIdPieza()));
    }

    private void abrirEditar() {
        if (conexion == null || pieza == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionycatalogoart/vistas/pieza-form.fxml"));
            Parent root = loader.load();

            PiezaFormController controller = loader.getController();
            controller.setConexion(conexion);
            controller.setPieza(pieza);

            Stage stage = new Stage();
            stage.setTitle("Editar pieza - " + pieza.getNombrePieza());
            stage.initModality(Modality.APPLICATION_MODAL);
            if (btnEditar.getScene() != null) {
                stage.initOwner(btnEditar.getScene().getWindow());
            }
            stage.setScene(new Scene(root));
            stage.showAndWait();

            recargarPieza();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario de edición: " + e.getMessage());
        }
    }

    private void abrirCambiarEstado() {
        if (conexion == null || pieza == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionycatalogoart/vistas/cambiar-estado.fxml"));
            Parent root = loader.load();

            CambiarEstadoController controller = loader.getController();
            controller.setConexion(conexion);
            controller.setPieza(pieza);
            controller.setOnGuardado(this::recargarPieza);

            Stage stage = new Stage();
            stage.setTitle("Cambiar estado");
            stage.initModality(Modality.APPLICATION_MODAL);
            if (btnCambiarEstado.getScene() != null) {
                stage.initOwner(btnCambiarEstado.getScene().getWindow());
            }
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana de cambio de estado: " + e.getMessage());
        }
    }

    private void archivarPieza() {
        if (piezaDAO == null || pieza == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Archivar pieza");
        confirm.setHeaderText("¿Archivar \"" + pieza.getNombrePieza() + "\"?");
        confirm.setContentText("La pieza pasará a estado Archivada y dejará de ser visible al público.");
        if (btnArchivar.getScene() != null) {
            confirm.initOwner(btnArchivar.getScene().getWindow());
        }

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() || res.get() != ButtonType.OK) return;

        try {
            int idUsuario = obtenerIdUsuarioActivo();
            piezaDAO.archivar(pieza.getIdPieza(), idUsuario);
            recargarPieza();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pieza archivada", "La pieza fue archivada correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al archivar", e.getMessage());
        }
    }

    private void eliminarPieza() {
        if (piezaDAO == null || pieza == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar pieza");
        confirm.setHeaderText("¿Eliminar permanentemente \"" + pieza.getNombrePieza() + "\"?");
        confirm.setContentText("Esta acción no se puede deshacer.");
        if (btnEliminar.getScene() != null) {
            confirm.initOwner(btnEliminar.getScene().getWindow());
        }

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() || res.get() != ButtonType.OK) return;

        try {
            piezaDAO.eliminar(pieza.getIdPieza());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pieza eliminada", "La pieza fue eliminada correctamente.");
            cerrar();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                    "No se pudo eliminar la pieza (puede tener ventas o préstamos asociados): " + e.getMessage());
        }
    }

    private int obtenerIdUsuarioActivo() throws SQLException {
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

    private String valorODefault(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? "—" : valor;
    }

    private void cerrar() {
        if (btnCerrar.getScene() != null) {
            Stage stage = (Stage) btnCerrar.getScene().getWindow();
            if (stage != null) {
                stage.close();
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (btnCerrar != null && btnCerrar.getScene() != null) {
            alert.initOwner(btnCerrar.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
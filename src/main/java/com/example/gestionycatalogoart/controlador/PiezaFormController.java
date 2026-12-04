package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ColeccionDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.MaterialDAO;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.TecnicaDAO;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.example.gestionycatalogoart.modelo.Fotografia;
import com.example.gestionycatalogoart.modelo.Material;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.PiezaMaterial;
import com.example.gestionycatalogoart.modelo.Tecnica;
import com.example.gestionycatalogoart.modelo.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class PiezaFormController implements Controller {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Coleccion> cmbColeccion;
    @FXML private ComboBox<Tecnica> cmbTecnica;
    @FXML private TextField txtMedidas;
    @FXML private TextArea txtConcepto;

    @FXML private TextField txtPrecio;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtUbicacion;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<Material> cmbMaterial;
    @FXML private TextField txtCantidad;
    @FXML private Button btnAgregarMaterial;
    @FXML private ListView<PiezaMaterial> lstMateriales;
    @FXML private Button btnFotos;
    @FXML private CheckBox chkVisible;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private PiezaDAO piezaDAO;
    private ColeccionDAO coleccionDAO;
    private TecnicaDAO tecnicaDAO;
    private MaterialDAO materialDAO;
    private UsuarioDAO usuarioDAO;

    private Pieza piezaEditar;
    private final ObservableList<PiezaMaterial> materialesAsignados = FXCollections.observableArrayList();
    private final List<File> archivosFotosNuevas = new ArrayList<>();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                "Pintura", "Escultura", "Fotografía", "Grabado", "Ilustración", "Arte objeto", "Otro"
        ));
        cmbEstado.setItems(FXCollections.observableArrayList(Pieza.ESTADOS));
        cmbEstado.setValue("En proceso");
        dpFecha.setValue(LocalDate.now());
        lstMateriales.setItems(materialesAsignados);

        btnAgregarMaterial.setOnAction(e -> agregarMaterial());
        btnFotos.setOnAction(e -> seleccionarFotos());
        btnGuardar.setOnAction(e -> guardar());
        btnCancelar.setOnAction(e -> cerrar());

        lstMateriales.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                quitarMaterialSeleccionado();
            }
        });
        lstMateriales.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE || e.getCode() == KeyCode.BACK_SPACE) {
                quitarMaterialSeleccionado();
            }
        });
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.piezaDAO = new PiezaDAO(conexion);
        this.coleccionDAO = new ColeccionDAO(conexion);
        this.tecnicaDAO = new TecnicaDAO(conexion);
        this.materialDAO = new MaterialDAO(conexion);
        this.usuarioDAO = new UsuarioDAO(conexion);

        cargarCombos();
        if (piezaEditar != null) {
            cargarDatosEdicion();
        }
    }

    public void setPieza(Pieza pieza) {
        this.piezaEditar = pieza;
        if (pieza != null) {
            lblTitulo.setText("Editar pieza");
            if (piezaDAO != null) {
                cargarDatosEdicion();
            }
        }
    }

    private void cargarCombos() {
        try {
            ObservableList<Coleccion> colecciones = FXCollections.observableArrayList();
            Coleccion sinColeccion = new Coleccion(0, "Sin colección", null, true);
            colecciones.add(sinColeccion);
            colecciones.addAll(coleccionDAO.listar());
            cmbColeccion.setItems(colecciones);
            cmbColeccion.setValue(sinColeccion);

            cmbTecnica.setItems(FXCollections.observableArrayList(tecnicaDAO.listar()));
            cmbMaterial.setItems(FXCollections.observableArrayList(materialDAO.listar()));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar catálogos", e.getMessage());
        }
    }

    private void cargarDatosEdicion() {
        try {
            Pieza completa = piezaDAO.buscarPorId(piezaEditar.getIdPieza());
            if (completa != null) {
                this.piezaEditar = completa;
            }
        } catch (SQLException ignored) {
        }

        txtNombre.setText(piezaEditar.getNombrePieza());
        cmbTipo.setValue(piezaEditar.getTipo());
        cmbTipo.getEditor().setText(piezaEditar.getTipo() != null ? piezaEditar.getTipo() : "");
        txtMedidas.setText(piezaEditar.getMedidas() != null ? piezaEditar.getMedidas() : "");
        txtConcepto.setText(piezaEditar.getConcepto() != null ? piezaEditar.getConcepto() : "");
        txtPrecio.setText(String.format(java.util.Locale.US, "%.2f", piezaEditar.getPrecio()));
        cmbEstado.setValue(piezaEditar.getEstado());
        txtUbicacion.setText(piezaEditar.getUbicacionActual() != null ? piezaEditar.getUbicacionActual() : "");
        dpFecha.setValue(piezaEditar.getFechaCreacion());
        chkVisible.setSelected(piezaEditar.isVisiblePublico());

        if (piezaEditar.getColeccion() != null) {
            for (Coleccion c : cmbColeccion.getItems()) {
                if (c.getIdColeccion() == piezaEditar.getColeccion().getIdColeccion()) {
                    cmbColeccion.setValue(c);
                    break;
                }
            }
        } else if (!cmbColeccion.getItems().isEmpty()) {
            cmbColeccion.setValue(cmbColeccion.getItems().get(0));
        }

        if (piezaEditar.getTecnica() != null) {
            for (Tecnica t : cmbTecnica.getItems()) {
                if (t.getIdTecnica() == piezaEditar.getTecnica().getIdTecnica()) {
                    cmbTecnica.setValue(t);
                    break;
                }
            }
        }

        if (piezaEditar.getMateriales() != null) {
            materialesAsignados.setAll(piezaEditar.getMateriales());
        }

        int fotosExistentes = piezaEditar.getFotografias() != null ? piezaEditar.getFotografias().size() : 0;
        if (fotosExistentes > 0) {
            btnFotos.setText("Agregar más (" + fotosExistentes + " guardadas)");
        }
    }

    private void agregarMaterial() {
        Material material = cmbMaterial.getValue();
        if (material == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Material requerido", "Selecciona un material para agregar.");
            cmbMaterial.requestFocus();
            return;
        }

        String cantidad = txtCantidad.getText() != null ? txtCantidad.getText().trim() : "";

        for (int i = 0; i < materialesAsignados.size(); i++) {
            PiezaMaterial pm = materialesAsignados.get(i);
            if (pm.getMaterial() != null && pm.getMaterial().getIdMaterial() == material.getIdMaterial()) {
                pm.setCantidadAprox(cantidad);
                materialesAsignados.set(i, pm);
                cmbMaterial.getSelectionModel().clearSelection();
                txtCantidad.clear();
                return;
            }
        }

        materialesAsignados.add(new PiezaMaterial(piezaEditar, material, cantidad));
        cmbMaterial.getSelectionModel().clearSelection();
        txtCantidad.clear();
    }

    private void quitarMaterialSeleccionado() {
        PiezaMaterial sel = lstMateriales.getSelectionModel().getSelectedItem();
        if (sel != null) {
            materialesAsignados.remove(sel);
        }
    }

    private void seleccionarFotos() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar fotografías de la pieza");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );

        Stage stage = (Stage) btnFotos.getScene().getWindow();
        List<File> seleccionados = fileChooser.showOpenMultipleDialog(stage);
        if (seleccionados != null && !seleccionados.isEmpty()) {
            archivosFotosNuevas.addAll(seleccionados);
            btnFotos.setText(archivosFotosNuevas.size() + " archivo(s) nuevo(s)");
        }
    }

    private void guardar() {
        if (piezaDAO == null) return;

        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String tipo = cmbTipo.getEditor().getText() != null ? cmbTipo.getEditor().getText().trim() : "";
        Coleccion colSel = cmbColeccion.getValue();
        Coleccion coleccion = (colSel != null && colSel.getIdColeccion() > 0) ? colSel : null;
        Tecnica tecnica = cmbTecnica.getValue();
        String medidas = txtMedidas.getText() != null ? txtMedidas.getText().trim() : "";
        String concepto = txtConcepto.getText() != null ? txtConcepto.getText().trim() : "";
        String textoPrecio = txtPrecio.getText() != null ? txtPrecio.getText().trim() : "";
        String estado = cmbEstado.getValue();
        String ubicacion = txtUbicacion.getText() != null ? txtUbicacion.getText().trim() : "";
        LocalDate fechaCreacion = dpFecha.getValue();
        boolean visible = chkVisible.isSelected();

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre de la pieza.");
            txtNombre.requestFocus();
            return;
        }
        if (tecnica == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Selecciona una técnica.");
            cmbTecnica.requestFocus();
            return;
        }
        if (esVacio(estado)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Selecciona el estado de la pieza.");
            cmbEstado.requestFocus();
            return;
        }

        double precio = 0.0;
        if (!textoPrecio.isEmpty()) {
            try {
                precio = Double.parseDouble(textoPrecio.replace(",", "."));
                if (precio < 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Precio inválido", "El precio no puede ser negativo.");
                    txtPrecio.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Precio inválido", "Ingresa un valor numérico válido en el precio.");
                txtPrecio.requestFocus();
                return;
            }
        }

        try {
            int idUsuario = obtenerIdUsuarioActivo();

            if (piezaEditar == null) {
                Pieza nueva = new Pieza();
                nueva.setNombrePieza(nombre);
                nueva.setTipo(tipo.isEmpty() ? null : tipo);
                nueva.setColeccion(coleccion);
                nueva.setTecnica(tecnica);
                nueva.setMedidas(medidas.isEmpty() ? null : medidas);
                nueva.setConcepto(concepto.isEmpty() ? null : concepto);
                nueva.setPrecio(precio);
                nueva.setEstado(estado);
                nueva.setUbicacionActual(ubicacion.isEmpty() ? "Taller" : ubicacion);
                nueva.setFechaCreacion(fechaCreacion);
                nueva.setVisiblePublico(visible);

                piezaDAO.insertar(nueva, idUsuario);
                guardarMaterialesYFotos(nueva.getIdPieza(), true);

                mostrarAlerta(Alert.AlertType.INFORMATION, "Pieza registrada", "La pieza se guardó correctamente.");
            } else {
                String estadoAnterior = piezaEditar.getEstado();
                String ubicacionAnterior = piezaEditar.getUbicacionActual();

                piezaEditar.setNombrePieza(nombre);
                piezaEditar.setTipo(tipo.isEmpty() ? null : tipo);
                piezaEditar.setColeccion(coleccion);
                piezaEditar.setTecnica(tecnica);
                piezaEditar.setMedidas(medidas.isEmpty() ? null : medidas);
                piezaEditar.setConcepto(concepto.isEmpty() ? null : concepto);
                piezaEditar.setPrecio(precio);
                piezaEditar.setFechaCreacion(fechaCreacion);
                piezaEditar.setVisiblePublico(visible);

                piezaDAO.actualizar(piezaEditar);

                String ubicacionFinal = ubicacion.isEmpty() ? ubicacionAnterior : ubicacion;
                if (!Objects.equals(estadoAnterior, estado) || !Objects.equals(ubicacionAnterior, ubicacionFinal)) {
                    piezaDAO.cambiarEstado(piezaEditar.getIdPieza(), estado, ubicacionFinal, idUsuario);
                }

                guardarMaterialesYFotos(piezaEditar.getIdPieza(), false);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Pieza actualizada", "Los datos de la pieza se actualizaron correctamente.");
            }

            cerrar();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", "No se pudo guardar la pieza: " + e.getMessage());
        }
    }

    private void guardarMaterialesYFotos(int idPieza, boolean esNueva) throws SQLException {
        if (!esNueva) {
            List<PiezaMaterial> actuales = piezaDAO.listarMateriales(idPieza);
            Set<Integer> idsNuevos = new HashSet<>();
            for (PiezaMaterial pm : materialesAsignados) {
                idsNuevos.add(pm.getMaterial().getIdMaterial());
            }
            for (PiezaMaterial prev : actuales) {
                if (!idsNuevos.contains(prev.getMaterial().getIdMaterial())) {
                    piezaDAO.quitarMaterial(idPieza, prev.getMaterial().getIdMaterial());
                }
            }
        }

        for (PiezaMaterial pm : materialesAsignados) {
            piezaDAO.asignarMaterial(idPieza, pm.getMaterial().getIdMaterial(), pm.getCantidadAprox());
        }

        boolean tieneFotos = !piezaDAO.listarFotografias(idPieza).isEmpty();
        for (int i = 0; i < archivosFotosNuevas.size(); i++) {
            File archivo = archivosFotosNuevas.get(i);
            Fotografia foto = new Fotografia();
            foto.setIdPieza(idPieza);
            foto.setUrlImagen(archivo.getAbsolutePath());
            foto.setEsPrincipal(!tieneFotos && i == 0);
            piezaDAO.agregarFotografia(foto);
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

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void cerrar() {
        if (btnCancelar.getScene() != null) {
            Stage stage = (Stage) btnCancelar.getScene().getWindow();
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
        if (btnGuardar != null && btnGuardar.getScene() != null) {
            alert.initOwner(btnGuardar.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
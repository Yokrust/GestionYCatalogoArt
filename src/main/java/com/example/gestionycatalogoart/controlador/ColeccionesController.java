package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ColeccionDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.MaterialDAO;
import com.example.gestionycatalogoart.dao.TecnicaDAO;
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.example.gestionycatalogoart.modelo.Material;
import com.example.gestionycatalogoart.modelo.Tecnica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ColeccionesController implements Controller {

    @FXML private ListView<Coleccion> lstColecciones;
    @FXML private TextField txtNombreColeccion;
    @FXML private TextField txtDescColeccion;
    @FXML private CheckBox chkActiva;
    @FXML private Button btnGuardarColeccion;
    @FXML private Button btnLimpiarColeccion;

    @FXML private ListView<Tecnica> lstTecnicas;
    @FXML private TextField txtNombreTecnica;
    @FXML private TextField txtDescTecnica;
    @FXML private Button btnGuardarTecnica;
    @FXML private Button btnLimpiarTecnica;

    @FXML private ListView<Material> lstMateriales;
    @FXML private TextField txtNombreMaterial;
    @FXML private TextField txtDescMaterial;
    @FXML private Button btnGuardarMaterial;
    @FXML private Button btnLimpiarMaterial;

    private ColeccionDAO coleccionDAO;
    private TecnicaDAO tecnicaDAO;
    private MaterialDAO materialDAO;

    private final ObservableList<Coleccion> listaColecciones = FXCollections.observableArrayList();
    private final ObservableList<Tecnica> listaTecnicas = FXCollections.observableArrayList();
    private final ObservableList<Material> listaMateriales = FXCollections.observableArrayList();

    private Coleccion coleccionSeleccionada;
    private Tecnica tecnicaSeleccionada;
    private Material materialSeleccionado;

    @FXML
    public void initialize() {
        lstColecciones.setItems(listaColecciones);
        lstTecnicas.setItems(listaTecnicas);
        lstMateriales.setItems(listaMateriales);

        lstColecciones.getSelectionModel().selectedItemProperty().addListener(
                (obs, ant, act) -> seleccionarColeccion(act)
        );
        btnGuardarColeccion.setOnAction(e -> guardarColeccion());
        btnLimpiarColeccion.setOnAction(e -> limpiarColeccion());
        txtNombreColeccion.setOnAction(e -> txtDescColeccion.requestFocus());
        txtDescColeccion.setOnAction(e -> guardarColeccion());

        lstTecnicas.getSelectionModel().selectedItemProperty().addListener(
                (obs, ant, act) -> seleccionarTecnica(act)
        );
        btnGuardarTecnica.setOnAction(e -> guardarTecnica());
        btnLimpiarTecnica.setOnAction(e -> limpiarTecnica());
        txtNombreTecnica.setOnAction(e -> txtDescTecnica.requestFocus());
        txtDescTecnica.setOnAction(e -> guardarTecnica());

        lstMateriales.getSelectionModel().selectedItemProperty().addListener(
                (obs, ant, act) -> seleccionarMaterial(act)
        );
        btnGuardarMaterial.setOnAction(e -> guardarMaterial());
        btnLimpiarMaterial.setOnAction(e -> limpiarMaterial());
        txtNombreMaterial.setOnAction(e -> txtDescMaterial.requestFocus());
        txtDescMaterial.setOnAction(e -> guardarMaterial());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.coleccionDAO = new ColeccionDAO(conexion);
        this.tecnicaDAO = new TecnicaDAO(conexion);
        this.materialDAO = new MaterialDAO(conexion);

        cargarTodo();
    }

    public void cargarTodo() {
        cargarColecciones();
        cargarTecnicas();
        cargarMateriales();
    }

    private void cargarColecciones() {
        if (coleccionDAO == null) return;
        try {
            listaColecciones.setAll(coleccionDAO.listar());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar las colecciones: " + e.getMessage());
        }
    }

    private void seleccionarColeccion(Coleccion col) {
        this.coleccionSeleccionada = col;
        if (col == null) return;
        txtNombreColeccion.setText(col.getNombreColeccion());
        txtDescColeccion.setText(col.getDescripcionColeccion() != null ? col.getDescripcionColeccion() : "");
        chkActiva.setSelected(col.isActiva());
    }

    private void guardarColeccion() {
        if (coleccionDAO == null) return;
        String nombre = txtNombreColeccion.getText() != null ? txtNombreColeccion.getText().trim() : "";
        String desc = txtDescColeccion.getText() != null ? txtDescColeccion.getText().trim() : "";
        boolean activa = chkActiva.isSelected();

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre de la colección.");
            txtNombreColeccion.requestFocus();
            return;
        }

        try {
            if (coleccionSeleccionada == null) {
                Coleccion nueva = new Coleccion();
                nueva.setNombreColeccion(nombre);
                nueva.setDescripcionColeccion(desc.isEmpty() ? null : desc);
                nueva.setActiva(activa);
                coleccionDAO.insertar(nueva);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Colección registrada", "La colección se guardó correctamente.");
            } else {
                coleccionSeleccionada.setNombreColeccion(nombre);
                coleccionSeleccionada.setDescripcionColeccion(desc.isEmpty() ? null : desc);
                coleccionSeleccionada.setActiva(activa);
                coleccionDAO.actualizar(coleccionSeleccionada);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Colección actualizada", "La colección se actualizó correctamente.");
            }
            limpiarColeccion();
            cargarColecciones();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre duplicado", "Ya existe una colección con ese nombre.");
            txtNombreColeccion.requestFocus();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar colección", e.getMessage());
        }
    }

    private void limpiarColeccion() {
        coleccionSeleccionada = null;
        lstColecciones.getSelectionModel().clearSelection();
        txtNombreColeccion.clear();
        txtDescColeccion.clear();
        chkActiva.setSelected(true);
    }

    private void cargarTecnicas() {
        if (tecnicaDAO == null) return;
        try {
            listaTecnicas.setAll(tecnicaDAO.listar());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar las técnicas: " + e.getMessage());
        }
    }

    private void seleccionarTecnica(Tecnica tec) {
        this.tecnicaSeleccionada = tec;
        if (tec == null) return;
        txtNombreTecnica.setText(tec.getNombreTecnica());
        txtDescTecnica.setText(tec.getDescripcionTecnica() != null ? tec.getDescripcionTecnica() : "");
    }

    private void guardarTecnica() {
        if (tecnicaDAO == null) return;
        String nombre = txtNombreTecnica.getText() != null ? txtNombreTecnica.getText().trim() : "";
        String desc = txtDescTecnica.getText() != null ? txtDescTecnica.getText().trim() : "";

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre de la técnica.");
            txtNombreTecnica.requestFocus();
            return;
        }

        try {
            if (tecnicaSeleccionada == null) {
                Tecnica nueva = new Tecnica();
                nueva.setNombreTecnica(nombre);
                nueva.setDescripcionTecnica(desc);
                tecnicaDAO.insertar(nueva);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Técnica registrada", "La técnica se guardó correctamente.");
            } else {
                tecnicaSeleccionada.setNombreTecnica(nombre);
                tecnicaSeleccionada.setDescripcionTecnica(desc);
                tecnicaDAO.actualizar(tecnicaSeleccionada);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Técnica actualizada", "La técnica se actualizó correctamente.");
            }
            limpiarTecnica();
            cargarTecnicas();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre duplicado", "Ya existe una técnica con ese nombre.");
            txtNombreTecnica.requestFocus();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar técnica", e.getMessage());
        }
    }

    private void limpiarTecnica() {
        tecnicaSeleccionada = null;
        lstTecnicas.getSelectionModel().clearSelection();
        txtNombreTecnica.clear();
        txtDescTecnica.clear();
    }

    private void cargarMateriales() {
        if (materialDAO == null) return;
        try {
            listaMateriales.setAll(materialDAO.listar());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los materiales: " + e.getMessage());
        }
    }

    private void seleccionarMaterial(Material mat) {
        this.materialSeleccionado = mat;
        if (mat == null) return;
        txtNombreMaterial.setText(mat.getNombreMaterial());
        txtDescMaterial.setText(mat.getDescripcionMaterial() != null ? mat.getDescripcionMaterial() : "");
    }

    private void guardarMaterial() {
        if (materialDAO == null) return;
        String nombre = txtNombreMaterial.getText() != null ? txtNombreMaterial.getText().trim() : "";
        String desc = txtDescMaterial.getText() != null ? txtDescMaterial.getText().trim() : "";

        if (nombre.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campo obligatorio", "Ingresa el nombre del material.");
            txtNombreMaterial.requestFocus();
            return;
        }

        try {
            if (materialSeleccionado == null) {
                Material nuevo = new Material();
                nuevo.setNombreMaterial(nombre);
                nuevo.setDescripcionMaterial(desc);
                materialDAO.insertar(nuevo);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Material registrado", "El material se guardó correctamente.");
            } else {
                materialSeleccionado.setNombreMaterial(nombre);
                materialSeleccionado.setDescripcionMaterial(desc);
                materialDAO.actualizar(materialSeleccionado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Material actualizado", "El material se actualizó correctamente.");
            }
            limpiarMaterial();
            cargarMateriales();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre duplicado", "Ya existe un material con ese nombre.");
            txtNombreMaterial.requestFocus();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar material", e.getMessage());
        }
    }

    private void limpiarMaterial() {
        materialSeleccionado = null;
        lstMateriales.getSelectionModel().clearSelection();
        txtNombreMaterial.clear();
        txtDescMaterial.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (btnGuardarColeccion != null && btnGuardarColeccion.getScene() != null) {
            alert.initOwner(btnGuardarColeccion.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ColeccionDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.MaterialDAO;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.TecnicaDAO;
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.example.gestionycatalogoart.modelo.Material;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.Tecnica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class CatalogoController implements Controller {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<Coleccion> cmbColeccion;
    @FXML private ComboBox<Tecnica> cmbTecnica;
    @FXML private ComboBox<Material> cmbMaterial;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbUbicacion;
    @FXML private TextField txtPrecioMin;
    @FXML private TextField txtPrecioMax;

    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Pieza> tblPiezas;
    @FXML private TableColumn<Pieza, Integer> colId;
    @FXML private TableColumn<Pieza, String> colNombre;
    @FXML private TableColumn<Pieza, String> colColeccion;
    @FXML private TableColumn<Pieza, String> colEstado;
    @FXML private TableColumn<Pieza, String> colUbicacion;
    @FXML private TableColumn<Pieza, Double> colPrecio;

    @FXML private Button btnNueva;
    @FXML private Button btnDetalle;

    private ConexionBD conexion;
    private PiezaDAO piezaDAO;
    private ColeccionDAO coleccionDAO;
    private TecnicaDAO tecnicaDAO;
    private MaterialDAO materialDAO;

    private final ObservableList<Pieza> listaPiezas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        configurarEstados();
        configurarEventos();
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.conexion = conexion;
        this.piezaDAO = new PiezaDAO(conexion);
        this.coleccionDAO = new ColeccionDAO(conexion);
        this.tecnicaDAO = new TecnicaDAO(conexion);
        this.materialDAO = new MaterialDAO(conexion);

        cargarCombos();
        cargarPiezas();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<Pieza, Integer>("idPieza"));
        colNombre.setCellValueFactory(new PropertyValueFactory<Pieza, String>("nombrePieza"));
        colColeccion.setCellValueFactory(new PropertyValueFactory<Pieza, String>("nombreColeccion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<Pieza, String>("estado"));
        colUbicacion.setCellValueFactory(new PropertyValueFactory<Pieza, String>("ubicacionActual"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<Pieza, Double>("precio"));

        colPrecio.setCellFactory(col -> new TableCell<Pieza, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : String.format("$%.2f", precio));
            }
        });

        tblPiezas.setItems(listaPiezas);
    }

    private void configurarEstados() {
        ObservableList<String> estados = FXCollections.observableArrayList("Todos");
        estados.addAll(Pieza.ESTADOS);
        cmbEstado.setItems(estados);
        cmbEstado.setValue("Todos");
    }

    private void configurarEventos() {
        btnBuscar.setOnAction(e -> buscar());
        btnLimpiar.setOnAction(e -> limpiarFiltros());
        btnNueva.setOnAction(e -> abrirModal(
                "/com/example/gestionycatalogoart/vistas/pieza-form.fxml",
                "Nueva pieza",
                false
        ));
        btnDetalle.setOnAction(e -> abrirDetalleSeleccionada());

        txtNombre.setOnAction(e -> buscar());
        txtPrecioMin.setOnAction(e -> buscar());
        txtPrecioMax.setOnAction(e -> buscar());

        tblPiezas.setRowFactory(tv -> {
            TableRow<Pieza> row = new TableRow<Pieza>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    abrirDetalleSeleccionada();
                }
            });
            return row;
        });
    }

    private void cargarCombos() {
        try {
            ObservableList<Coleccion> colecciones = FXCollections.observableArrayList();
            Coleccion todasCol = new Coleccion(0, "Todas", null, true);
            colecciones.add(todasCol);
            colecciones.addAll(coleccionDAO.listar());
            cmbColeccion.setItems(colecciones);
            cmbColeccion.setValue(todasCol);

            ObservableList<Tecnica> tecnicas = FXCollections.observableArrayList();
            Tecnica todasTec = new Tecnica(0, "Todas", null);
            tecnicas.add(todasTec);
            tecnicas.addAll(tecnicaDAO.listar());
            cmbTecnica.setItems(tecnicas);
            cmbTecnica.setValue(todasTec);

            ObservableList<Material> materiales = FXCollections.observableArrayList();
            Material todosMat = new Material(0, "Todos", null);
            materiales.add(todosMat);
            materiales.addAll(materialDAO.listar());
            cmbMaterial.setItems(materiales);
            cmbMaterial.setValue(todosMat);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar filtros", e.getMessage());
        }
    }

    public void cargarPiezas() {
        if (piezaDAO == null) return;
        try {
            List<Pieza> todas = piezaDAO.listar();
            listaPiezas.setAll(todas);
            actualizarOpcionesUbicacion(todas);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar piezas", e.getMessage());
        }
    }

    private void actualizarOpcionesUbicacion(List<Pieza> piezas) {
        String textoActual = cmbUbicacion.getEditor().getText();
        List<String> ubicaciones = piezas.stream()
                .map(Pieza::getUbicacionActual)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        cmbUbicacion.setItems(FXCollections.observableArrayList(ubicaciones));
        if (!esVacio(textoActual)) {
            cmbUbicacion.getEditor().setText(textoActual);
        }
    }

    private void buscar() {
        if (piezaDAO == null) return;

        PiezaDAO.Filtro filtro = new PiezaDAO.Filtro();
        filtro.nombre = txtNombre.getText();

        Coleccion colSel = cmbColeccion.getValue();
        if (colSel != null && colSel.getIdColeccion() > 0) {
            filtro.coleccion = colSel;
        }

        Tecnica tecSel = cmbTecnica.getValue();
        if (tecSel != null && tecSel.getIdTecnica() > 0) {
            filtro.tecnica = tecSel;
        }

        Material matSel = cmbMaterial.getValue();
        if (matSel != null && matSel.getIdMaterial() > 0) {
            filtro.material = matSel;
        }

        String estSel = cmbEstado.getValue();
        if (!esVacio(estSel) && !"Todos".equalsIgnoreCase(estSel.trim())) {
            filtro.estado = estSel;
        }

        String ubicacionTxt = cmbUbicacion.getEditor().getText();
        if (!esVacio(ubicacionTxt) && !"Todas".equalsIgnoreCase(ubicacionTxt.trim())) {
            filtro.ubicacion = ubicacionTxt.trim();
        }

        try {
            if (!esVacio(txtPrecioMin.getText())) {
                filtro.precioMinimo = Double.valueOf(txtPrecioMin.getText().trim());
            }
            if (!esVacio(txtPrecioMax.getText())) {
                filtro.precioMaximo = Double.valueOf(txtPrecioMax.getText().trim());
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Precio inválido",
                    "Ingresa valores numéricos válidos en precio mínimo y máximo.");
            return;
        }

        try {
            listaPiezas.setAll(piezaDAO.buscar(filtro));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la búsqueda", e.getMessage());
        }
    }

    private void limpiarFiltros() {
        txtNombre.clear();
        if (!cmbColeccion.getItems().isEmpty()) cmbColeccion.setValue(cmbColeccion.getItems().get(0));
        if (!cmbTecnica.getItems().isEmpty()) cmbTecnica.setValue(cmbTecnica.getItems().get(0));
        if (!cmbMaterial.getItems().isEmpty()) cmbMaterial.setValue(cmbMaterial.getItems().get(0));
        cmbEstado.setValue("Todos");
        cmbUbicacion.setValue(null);
        cmbUbicacion.getEditor().clear();
        txtPrecioMin.clear();
        txtPrecioMax.clear();
        cargarPiezas();
    }

    private void abrirDetalleSeleccionada() {
        Pieza seleccionada = tblPiezas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una pieza de la tabla.");
            return;
        }
        abrirModal(
                "/com/example/gestionycatalogoart/vistas/detalle-pieza-view.fxml",
                "Detalle - " + seleccionada.getNombrePieza(),
                true
        );
    }

    private void abrirModal(String rutaFxml, String titulo, boolean esDetalle) {
        if (conexion == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof Controller) {
                ((Controller) controller).setConexion(conexion);
            }
            // Si DetallePiezaController implementa setPieza(Pieza), puedes descomentar:
            // if (esDetalle && controller instanceof DetallePiezaController) {
            //     ((DetallePiezaController) controller).setPieza(tblPiezas.getSelectionModel().getSelectedItem());
            // }

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            if (tblPiezas != null && tblPiezas.getScene() != null) {
                stage.initOwner(tblPiezas.getScene().getWindow());
            }
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarPiezas();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana: " + e.getMessage());
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (tblPiezas != null && tblPiezas.getScene() != null) {
            alert.initOwner(tblPiezas.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ColeccionDAO;
import com.example.gestionycatalogoart.dao.ConexionBD;
import com.example.gestionycatalogoart.dao.PiezaDAO;
import com.example.gestionycatalogoart.dao.SolicitudInteresDAO;
import com.example.gestionycatalogoart.modelo.Coleccion;
import com.example.gestionycatalogoart.modelo.Fotografia;
import com.example.gestionycatalogoart.modelo.Pieza;
import com.example.gestionycatalogoart.modelo.SolicitudInteres;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.File;
import java.sql.SQLException;
import java.util.List;

public class CatalogoPublicoController implements Controller {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<Coleccion> cmbColeccion;
    @FXML private Button btnBuscar;
    @FXML private FlowPane flwPiezas;

    @FXML private Label lblSeleccion;
    @FXML private TextField txtInteresado;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtMensaje;
    @FXML private Button btnEnviar;

    private PiezaDAO piezaDAO;
    private ColeccionDAO coleccionDAO;
    private SolicitudInteresDAO solicitudDAO;

    private Pieza piezaSeleccionada;
    private VBox tarjetaSeleccionada;

    private static final String ESTILO_TARJETA_NORMAL =
            "-fx-background-color: #ffffff; -fx-border-color: #d0d7de; -fx-border-width: 1.5; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";
    private static final String ESTILO_TARJETA_SELECCIONADA =
            "-fx-background-color: #f0f6ff; -fx-border-color: #0057c8; -fx-border-width: 2.5; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";

    @FXML
    public void initialize() {
        btnBuscar.setOnAction(e -> buscarPublicas());
        btnEnviar.setOnAction(e -> enviarSolicitud());
        txtNombre.setOnAction(e -> buscarPublicas());
        cmbColeccion.setOnAction(e -> buscarPublicas());
    }

    @Override
    public void setConexion(ConexionBD conexion) {
        this.piezaDAO = new PiezaDAO(conexion);
        this.coleccionDAO = new ColeccionDAO(conexion);
        this.solicitudDAO = new SolicitudInteresDAO(conexion);

        cargarColecciones();
        buscarPublicas();
    }

    private void cargarColecciones() {
        if (coleccionDAO == null) return;
        try {
            ObservableList<Coleccion> colecciones = FXCollections.observableArrayList();
            Coleccion todas = new Coleccion(0, "Todas", null, true);
            colecciones.add(todas);

            for (Coleccion coleccion : coleccionDAO.listar()) {
                if (coleccion.isActiva()) {
                    colecciones.add(coleccion);
                }
            }
            cmbColeccion.setItems(colecciones);
            cmbColeccion.setValue(todas);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar las colecciones: " + e.getMessage());
        }
    }

    public void buscarPublicas() {
        if (piezaDAO == null) return;

        PiezaDAO.Filtro filtro = new PiezaDAO.Filtro();
        filtro.soloVisibles = true;
        filtro.nombre = txtNombre.getText();

        Coleccion colSel = cmbColeccion.getValue();
        if (colSel != null && colSel.getIdColeccion() > 0) {
            filtro.coleccion = colSel;
        }

        try {
            List<Pieza> piezas = piezaDAO.buscar(filtro);
            renderizarTarjetas(piezas);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar catálogo", e.getMessage());
        }
    }

    private void renderizarTarjetas(List<Pieza> piezas) {
        flwPiezas.getChildren().clear();
        limpiarSeleccionPieza();

        if (piezas.isEmpty()) {
            Label lblVacio = new Label("No se encontraron obras disponibles con los filtros aplicados.");
            lblVacio.setStyle("-fx-text-fill: #57606a; -fx-font-size: 14px;");
            flwPiezas.getChildren().add(lblVacio);
            return;
        }

        for (Pieza pieza : piezas) {
            flwPiezas.getChildren().add(crearTarjetaPieza(pieza));
        }
    }

    private VBox crearTarjetaPieza(Pieza pieza) {
        VBox card = new VBox(8);
        card.setPrefWidth(220);
        card.setPadding(new Insets(12));
        card.setStyle(ESTILO_TARJETA_NORMAL);
        card.setCursor(Cursor.HAND);

        StackPane contenedorImg = new StackPane();
        contenedorImg.setPrefSize(196, 130);
        contenedorImg.setStyle("-fx-background-color: #f6f8fa; -fx-background-radius: 6;");

        ImageView imageView = cargarImagenPrincipal(pieza.getIdPieza());
        if (imageView != null) {
            contenedorImg.getChildren().add(imageView);
        } else {
            Label sinFoto = new Label("Sin imagen");
            sinFoto.setStyle("-fx-text-fill: #8c959f;");
            contenedorImg.getChildren().add(sinFoto);
        }

        Label lblNombre = new Label(pieza.getNombrePieza());
        lblNombre.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblNombre.setWrapText(true);

        String subtitulo = pieza.getNombreTecnica();
        if (!esVacio(pieza.getNombreColeccion())) {
            subtitulo += " · " + pieza.getNombreColeccion();
        }
        Label lblMeta = new Label(subtitulo);
        lblMeta.setStyle("-fx-text-fill: #57606a; -fx-font-size: 12px;");
        lblMeta.setWrapText(true);

        String tipo = !esVacio(pieza.getTipo()) ? pieza.getTipo() : "";
        String medidas = !esVacio(pieza.getMedidas()) ? " (" + pieza.getMedidas() + ")" : "";
        Label lblDetalles = new Label(tipo + medidas);
        lblDetalles.setStyle("-fx-text-fill: #57606a; -fx-font-size: 11px;");
        lblDetalles.setWrapText(true);

        Label lblPrecio = new Label(String.format("$%.2f · %s", pieza.getPrecio(), pieza.getEstado()));
        lblPrecio.setStyle("-fx-text-fill: #0057c8; -fx-font-weight: bold; -fx-font-size: 13px;");

        card.getChildren().addAll(contenedorImg, lblNombre, lblMeta, lblDetalles, lblPrecio);
        card.setOnMouseClicked(e -> seleccionarPieza(pieza, card));

        return card;
    }

    private ImageView cargarImagenPrincipal(int idPieza) {
        try {
            List<Fotografia> fotos = piezaDAO.listarFotografias(idPieza);
            if (fotos.isEmpty()) return null;

            String ruta = fotos.get(0).getUrlImagen();
            if (esVacio(ruta)) return null;

            String rutaLimpia = ruta.trim();
            String uri = (rutaLimpia.startsWith("http://")
                    || rutaLimpia.startsWith("https://")
                    || rutaLimpia.startsWith("file:"))
                    ? rutaLimpia
                    : new File(rutaLimpia).toURI().toString();

            Image img = new Image(uri, 196, 130, true, true, false);
            if (img.isError()) return null;

            ImageView iv = new ImageView(img);
            iv.setFitWidth(196);
            iv.setFitHeight(130);
            iv.setPreserveRatio(true);
            StackPane.setAlignment(iv, Pos.CENTER);
            return iv;
        } catch (Exception e) {
            return null;
        }
    }

    private void seleccionarPieza(Pieza pieza, VBox card) {
        if (tarjetaSeleccionada != null) {
            tarjetaSeleccionada.setStyle(ESTILO_TARJETA_NORMAL);
        }
        this.piezaSeleccionada = pieza;
        this.tarjetaSeleccionada = card;
        card.setStyle(ESTILO_TARJETA_SELECCIONADA);
        lblSeleccion.setText("Solicitud de interés · Pieza seleccionada: " + pieza.getNombrePieza());
    }

    private void limpiarSeleccionPieza() {
        this.piezaSeleccionada = null;
        this.tarjetaSeleccionada = null;
        lblSeleccion.setText("Solicitud de interés · Pieza seleccionada: —");
    }

    private void enviarSolicitud() {
        if (solicitudDAO == null) return;

        if (piezaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona una obra",
                    "Haz clic sobre una pieza del catálogo antes de enviar tu solicitud.");
            return;
        }

        String nombre = txtInteresado.getText() != null ? txtInteresado.getText().trim() : "";
        String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";
        String telefono = txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";
        String mensaje = txtMensaje.getText() != null ? txtMensaje.getText().trim() : "";

        if (nombre.isEmpty() || correo.isEmpty() || mensaje.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                    "Por favor completa tu nombre, correo y mensaje.");
            return;
        }

        SolicitudInteres solicitud = new SolicitudInteres();
        solicitud.setPieza(piezaSeleccionada);
        solicitud.setNombreInteresado(nombre);
        solicitud.setCorreoInteresado(correo);
        solicitud.setTelefonoInteresado(telefono);
        solicitud.setMensaje(mensaje);

        try {
            solicitudDAO.insertar(solicitud);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Solicitud enviada",
                    "Tu solicitud de interés por \"" + piezaSeleccionada.getNombrePieza() + "\" fue registrada.");
            limpiarFormularioSolicitud();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al enviar",
                    "No se pudo registrar la solicitud: " + e.getMessage());
        }
    }

    private void limpiarFormularioSolicitud() {
        txtInteresado.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        txtMensaje.clear();
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        if (btnEnviar != null && btnEnviar.getScene() != null) {
            alert.initOwner(btnEnviar.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
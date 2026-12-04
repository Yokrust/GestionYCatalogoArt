package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import com.example.gestionycatalogoart.dao.UsuarioDAO;
import com.example.gestionycatalogoart.modelo.Usuario;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.Properties;

public class LoginController {

    @FXML
    private TextField txtUrl;
    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtPassword;

    @FXML
    public void initialize() {
        txtUrl.setOnAction(e -> txtUsuario.requestFocus());
        txtUsuario.setOnAction(event -> txtPassword.requestFocus());
        txtPassword.setOnAction(event -> ingresar());

        txtUrl.setText("jdbc:mysql://localhost:3306/arte");
    }

    @FXML
    private void ingresar() {

        String url = txtUrl.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String password = txtPassword.getText();

        if (url.isEmpty()) {
            mostrarError("Ingrese la URL de conexión.");
            txtUrl.requestFocus();
            return;
        }
        if (usuario.isEmpty()) {
            mostrarError("Ingrese un usuario.");
            txtUsuario.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            mostrarError("Ingrese una contraseña.");
            txtPassword.requestFocus();
            return;
        }

        ConexionBD conexion = conectar();
        if (conexion == null) {
            return;
        }

        try {
            //Se valida contra la tabla Usuarios, no contra MySQL
            Usuario encontrado = new UsuarioDAO(conexion).autenticar(usuario, password);
            if (encontrado == null) {
                mostrarError("Usuario o contraseña incorrectos.");
                txtPassword.clear();
                txtPassword.requestFocus();
                return;
            }
            //La sesion se guarda ANTES de cargar la ventana: PrincipalController la consulta al iniciar
            Sesion.iniciar(encontrado);

            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/com/example/gestionycatalogoart/vistas/principal-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            PrincipalController controller = fxmlLoader.getController();
            controller.setConexion(conexion);

            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            stage.setTitle("Catalogo Art - " + encontrado.getNombre() + " (" + encontrado.getRol() + ")");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (SQLException | IOException e) {
            mostrarError("No se pudo iniciar sesión: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirCatalogoPublico() {
        ConexionBD conexion = conectar();
        if (conexion == null) {
            return;
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/com/example/gestionycatalogoart/vistas/catalogo-publico-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            CatalogoPublicoController controller = fxmlLoader.getController();
            controller.setConexion(conexion);

            Stage stage = new Stage();
            stage.setTitle("Catalogo publico");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el catálogo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private ConexionBD conectar() {
        Properties datos = new Properties();
        Path archivo = Paths.get("db.properties");
        if (Files.exists(archivo)) {
            try (InputStream entrada = Files.newInputStream(archivo)) {
                datos.load(entrada);
            } catch (IOException e) {
                mostrarError("No se pudo leer db.properties: " + e.getMessage());
                return null;
            }
        }
        ConexionBD conexion = new ConexionBD(txtUrl.getText().trim(),
                datos.getProperty("usuario", "root"), datos.getProperty("password", ""));
        if (!conexion.probarConexion()) {
            mostrarError("No se pudo conectar a la base de datos. Revisa la URL y que MySQL esté encendido.");
            return null;
        }
        return conexion;
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de Conexion.");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        //Obtener ventana principal
        Stage stage = null;
        if(txtUrl.getScene() != null)
            stage = (Stage) txtUrl.getScene().getWindow();
        if (stage != null){
            alerta.initOwner(stage); //Establecer componente padre
        }

        alerta.showAndWait();
    }

}

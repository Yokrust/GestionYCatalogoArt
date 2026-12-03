package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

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
        txtUsuario.setText("developer");
        txtPassword.setText("msql123");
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

        ConexionBD conexion = new ConexionBD(url, usuario, password);

        if (!conexion.probarConexion()) {
            mostrarError("No se pudo conectar: verifica la URL, el usuario, la contraseña o que PostgreSQL esté activo.");
            txtPassword.clear();
            txtPassword.requestFocus();
            return;
        }

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/com/example/gestionycatalogoart/vistas/principal-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            PrincipalController controller = fxmlLoader.getController();
            controller.setConexion(conexion);

            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            stage.setTitle("Catalogo Art");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana principal: " + e.getMessage());
            e.printStackTrace();
        }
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

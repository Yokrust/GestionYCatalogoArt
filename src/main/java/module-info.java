module com.example.gestionycatalogoart {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.gestionycatalogoart to javafx.fxml;
    exports com.example.gestionycatalogoart;
}
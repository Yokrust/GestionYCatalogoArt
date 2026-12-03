module com.example.gestionycatalogoart {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens com.example.gestionycatalogoart to javafx.fxml;
    // PropertyValueFactory lee los getters del modelo por reflexion (javafx.base)
    opens com.example.gestionycatalogoart.modelo to javafx.base;

    exports com.example.gestionycatalogoart;
    exports com.example.gestionycatalogoart.modelo;
    exports com.example.gestionycatalogoart.dao;
    exports com.example.gestionycatalogoart.controlador;
    opens com.example.gestionycatalogoart.controlador to javafx.fxml;
}

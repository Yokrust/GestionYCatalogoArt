package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.dao.ConexionBD;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class PrincipalController {

    @FXML
    private CambiarEstadoController cambiarEController;
    @FXML
    private CatalogoController catalogoController;
    @FXML
    private ClientesController clientesController;
    @FXML
    private ColaboradoresController colaboradoresController;
    @FXML
    private ColeccionesController coleccionesController;
    @FXML
    private DetallePiezaController detallePController;
    @FXML
    private PiezaFormController piezaFormController;
    @FXML
    private PrestamosController prestamosController;
    @FXML
    private ReportesController reportesController;
    @FXML
    private VentasController ventasController;

    @FXML
    private TabPane tabPrincipal;
    @FXML
    private Tab tabVentas;
    @FXML
    private Tab tabReportes;
    @FXML
    private Tab tabColaboradores;

    @FXML
    public void initialize() {
        if (!Sesion.esAdministrador()) {
            tabPrincipal.getTabs().removeAll(tabVentas, tabReportes, tabColaboradores);
        }
    }

    public void setConexion(ConexionBD conexion){
        if(cambiarEController != null)
            cambiarEController.setConexion(conexion);
        if(catalogoController != null)
            catalogoController.setConexion(conexion);
        if(clientesController!= null)
            clientesController.setConexion(conexion);
        if(colaboradoresController != null)
            colaboradoresController.setConexion(conexion);
        if(coleccionesController != null)
            coleccionesController.setConexion(conexion);
        if(detallePController != null)
            detallePController.setConexion(conexion);
        if(piezaFormController != null)
            piezaFormController.setConexion(conexion);
        if(prestamosController != null)
            prestamosController.setConexion(conexion);
        if(reportesController != null)
            reportesController.setConexion(conexion);
        if(ventasController != null)
            ventasController.setConexion(conexion);
    }
}

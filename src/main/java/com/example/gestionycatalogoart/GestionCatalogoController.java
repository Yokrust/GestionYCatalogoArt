package com.example.gestionycatalogoart;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class GestionCatalogoController {

    @FXML
    private TextField idText;
    @FXML
    private TextField nombreText;
    @FXML
    private TextField puestoText;
    @FXML
    private TextField salarioText;
    @FXML
    private CheckBox callCheckBox;
    @FXML
    private TableView<Pieza> tablaEmpleados;
    @FXML
    private TableColumn<Pieza, Integer> columnaId;
    @FXML
    private TableColumn<Pieza, String> columnaNombre;
    @FXML
    private TableColumn<Pieza, String > columnaPuesto;
    @FXML
    private TableColumn<Pieza, Double> columnaSalario;

    private ManejadorGestionCatalogo empleados;
    private ObservableList<Pieza> listaPiezas;

    public void configurarConexion(String url, String nombre, String password){
        empleados = new ManejadorGestionCatalogo(url, nombre, password);
        cargarDatos();
    }

    @FXML
    public void initialize() {

        //Configurar de donde se obtiene sus datos cada columna
        //(Atributo al que mapea cada columna)
        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        columnaSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));

        //Detectar cuando se selecciona un empleado
        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener(
                ((observable, oldValue, newValue) -> {
                    cargarSeleccion();
                })
        );

        nombreText.setOnAction(e -> puestoText.requestFocus());
        puestoText.setOnAction(e -> salarioText.requestFocus());
        salarioText.setOnAction(e -> guardar());
    }

    private void cargarSeleccion() {
        Pieza pieza = tablaEmpleados.getSelectionModel().getSelectedItem();
        if (pieza != null) {
            idText.setText(String.valueOf(pieza.getId()));
            nombreText.setText(pieza.getNombre());
            puestoText.setText(pieza.getPuesto());
            salarioText.setText(String.valueOf(pieza.getSalario()));
        }
    }


    @FXML
    private void cargarDatos() {
        try {
            if(callCheckBox.isSelected()) {
                listaPiezas = FXCollections.observableArrayList(empleados.getListaEmpleadosCS());
            } else {
                listaPiezas = FXCollections.observableArrayList(empleados.getListaEmpleadosPS());
            }

            tablaEmpleados.setItems(listaPiezas);
            limpiar();
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("No se pudieron cargar los empleados desde la base de datos",
                    "Error al cargar empleados", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void guardar(){
        try {
            String idtext = idText.getText();
            String nombre = nombreText.getText();
            String puesto = puestoText.getText();

            if(nombre.isEmpty()){
                mostrarAlerta("Debe ingresar un nombre.", "Error", Alert.AlertType.ERROR);
                nombreText.requestFocus();
                return;
            }
            else if(puesto.isEmpty()){
                mostrarAlerta("Debe ingresar un puesto.", "Error", Alert.AlertType.ERROR);
                puestoText.requestFocus();
                return;
            }

            Double salario = Double.parseDouble(salarioText.getText());
            int id;
            if (idtext.isEmpty()) {
                id = 0;
            } else {
                id = Integer.parseInt(idtext);
            }

            Pieza pieza = new Pieza(id, nombre, puesto, salario);
            try {
                int resultado;
                if (id == 0) {
                    if (callCheckBox.isSelected()){
                        resultado = empleados.insertarCS(pieza);
                    } else {
                        resultado = empleados.insertarPS(pieza);
                    }
                } else {
                    if(callCheckBox.isSelected()){
                        resultado = empleados.actualizarCS(pieza);
                    } else {
                        resultado = empleados.actualizarPS(pieza);
                    }
                }
                if (resultado > 0) {
                    cargarDatos();
                    mostrarAlerta("Pieza guardado correctamente", "Operacion exitosa", Alert.AlertType.INFORMATION);
                } else {
                    mostrarAlerta("No se modifico ningun registro", "Aviso", Alert.AlertType.WARNING);
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("El salario debe de ser un valor numerico", "Dato no Valido", Alert.AlertType.ERROR);
            salarioText.requestFocus();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.ERROR);
        }

    }

    @FXML
    private void eliminar(){
        try {
            int id = Integer.parseInt(idText.getText());

            if (confirmar(("¿Desea eliminar al usuario con id: " + id + "?"), "Conirmacion")){

                int resultado = 0;
                if (callCheckBox.isSelected())
                     resultado = empleados.eliminarCS(id);
                else
                    resultado = empleados.eliminarPS(id);

                if (resultado > 0) {
                    mostrarAlerta( "Pieza eliminado", "Operacion exitosa", Alert.AlertType.INFORMATION);
                    cargarDatos();
                } else {
                    mostrarAlerta( "No se modifico nuingun registro", "Aviso", Alert.AlertType.WARNING);
                }
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.ERROR);
        } catch (SQLException e){
            throw new RuntimeException(e);
        }

    }

    private void limpiar(){
        idText.clear();
        nombreText.clear();
        puestoText.clear();
        salarioText.clear();
        tablaEmpleados.getSelectionModel().clearSelection();

        nombreText.requestFocus();
    }

    @FXML
    private void buscarEmpleados() {
        try {
            // Obtener los valores de los TextField
            String nombre = nombreText.getText().trim();
            String puesto = puestoText.getText().trim();
            String textoSalario = salarioText.getText().trim();

            double salario = 0;

            if (!textoSalario.isEmpty()) {
                salario = Double.parseDouble(textoSalario);

                if (salario < 0) {
                    mostrarAlerta(
                            "El salario no puede ser negativo",
                            "Dato no válido",
                            Alert.AlertType.WARNING
                    );
                    return;
                }
            }

            // Buscar empleados y actualizar la tabla
            if(callCheckBox.isSelected())
                listaPiezas = FXCollections.observableArrayList(empleados.getEmpleadosPorFiltroCS(nombre, puesto, salario));
            else
                listaPiezas = FXCollections.observableArrayList(empleados.getEmpleadosPorFiltroPS(nombre, puesto, salario));

            tablaEmpleados.setItems(listaPiezas);

        } catch (NumberFormatException e) {
            mostrarAlerta(
                    "Introduce un salario válido",
                    "Dato no válido",
                    Alert.AlertType.WARNING
            );
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta(
                    "No se pudieron buscar los empleados desde la base de datos",
                    "Error al buscar empleados",
                    Alert.AlertType.ERROR
            );
        }
    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        //Obtener ventana principal
        Stage stage = null;
        if(tablaEmpleados.getScene() != null)
            stage = (Stage)tablaEmpleados.getScene().getWindow();
        if (stage != null){
            alerta.initOwner(stage); //Establecer componente padre
        }

        alerta.showAndWait();
    }

    private boolean confirmar(String mensaje, String titulo){
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        //Obtener ventana principal
        Stage stage = (Stage)tablaEmpleados.getScene().getWindow();
        if (stage != null){
            alerta.initOwner(stage); //Establecer componente padre
        }

        Optional<ButtonType> resultado = alerta.showAndWait();

        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}

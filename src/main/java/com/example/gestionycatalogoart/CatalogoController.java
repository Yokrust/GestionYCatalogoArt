package com.example.gestionycatalogoart;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.Optional;

public class CatalogoController {

    @FXML
    private TextField idText;

    @FXML
    private TextField nombreText;

    @FXML
    private TextField puestoText;

    @FXML
    private TextField salarioText;

    //Separación

    @FXML
    private TableView<Empleado> tablaEmpleados;

    @FXML
    private TableColumn<Empleado, Integer> columnaId;

    @FXML
    private TableColumn<Empleado, String> columnaNombre;

    @FXML
    private TableColumn<Empleado, String> columnaPuesto;

    @FXML
    private TableColumn<Empleado, Double> columnaSalario;

    private ManejadorEmpleados empleados;
    private ObservableList<Empleado> listaEmpleados;

    @FXML
    public void initialize(){
        empleados = new ManejadorEmpleados();
        /*
        Cambio de encbezados alternativo
        columna.setText("nombre")
         */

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
        cargarDatos();
    }
/*

    public CRUDEmpleadosSwing() {

        modelo = new DefaultTableModel(
                new String[]{"Id", "Nombre", "Puesto", "Salario"}, 0
        ) {
        };
        tablaEmpleados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEmpleados.setModel(modelo);
        cargarDatos();
        guardarButton2.addActionListener(e -> guardar());
        eliminarButton.addActionListener(e -> eliminar());
        limpiarButton.addActionListener(e -> limpiar());
        tablaEmpleados.addFocusListener(new FocusAdapter() {
        });
        tablaEmpleados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarSeleccion();
            }
        });
    }

    // NUEVO: main ahora aplica el estilo Nimbus antes de abrir la ventana
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        new CRUDEmpleadosSwing().mostrar();
    }
*/

    @FXML
    private void cargarSeleccion() {
        Empleado empleado = tablaEmpleados.getSelectionModel().getSelectedItem();
        if (empleado != null) {
            idText.setText(String.valueOf(empleado.getId()));
            nombreText.setText(empleado.getNombre());
            puestoText.setText(empleado.getPuesto());
            salarioText.setText(String.valueOf(empleado.getSalario()));
        }
        /*
        int renglon = tablaEmpleados.getSelectedRow();
        if (renglon != -1) {
            idText.setText(modelo.getValueAt(renglon, 0).toString());
            nombreText.setText(modelo.getValueAt(renglon, 1).toString());
            puestoText.setText(modelo.getValueAt(renglon, 2).toString());
            salarioText.setText(modelo.getValueAt(renglon, 3).toString());
        }
        */
    }
    @FXML
    private void cargarDatos() {
        listaEmpleados = FXCollections.observableArrayList(empleados.getListaEmpleados());
        tablaEmpleados.setItems(listaEmpleados);

        limpiar();
        /*
        modelo.setRowCount(0);
        for (Empleado empleado : empleados.getListaEmpleados()) {
            modelo.addRow(new Object[]{
                    empleado.getId(),
                    empleado.getNombre(),
                    empleado.getPuesto(),
                    empleado.getSalario(),
            });
            tablaEmpleados.setModel(modelo);
        }
        limpiar(); // CAMBIO: ahora va fuera del ciclo (antes se llamaba una vez por cada empleado)
        */
    }
/*
    // CAMBIO: ahora tiene try/catch para avisar cuando el id o el salario no son números
    */

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        //obtener la ventana principal
        Stage stage = (Stage)tablaEmpleados.getScene().getWindow();
        if(stage!=null){
            alerta.initOwner(stage); // establece la ventana principal como propietaria de la alerta
        }
        alerta.showAndWait();


    }

    @FXML
    private void guardar(){
        try {
            int id = Integer.parseInt(idText.getText());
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

            if (id == empleados.getSiguienteID()){ //Insertar
                empleados.insertar(nombre, puesto, salario);
            } else {
                empleados.actualizar(id, nombre, puesto, salario);
            }
            cargarDatos();

            mostrarAlerta("Empleado guardado correctamente",
                    "Operacion exitosa", Alert.AlertType.INFORMATION);

        } catch (NumberFormatException e) {
            mostrarAlerta( "El salario debe de ser un valor numerico",
                    "Dato no Valido", Alert.AlertType.ERROR);
            salarioText.clear();
            salarioText.requestFocus();
        } catch (IllegalArgumentException e) {
            mostrarAlerta( e.getMessage(), "Dato no valido", Alert.AlertType.ERROR);
        }

    }
    @FXML
    private void eliminar(){
        try {
            int id = Integer.parseInt(idText.getText());
            if (id == empleados.getSiguienteID()){
                mostrarAlerta( "No existe el usuario con id: " + id, "Dato no valido", Alert.AlertType.ERROR);
            }
            else if (confirmar(("¿Desea eliminar al usuario con id: " + id + "?"), "Conirmacion")){
                empleados.eliminar(id);
                cargarDatos();
                mostrarAlerta( "Empleado eliminado", "Operacion exitosa", Alert.AlertType.INFORMATION);
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage(), "Dato no valido", Alert.AlertType.ERROR);
        }

    }

    @FXML
    private void limpiar() {
        idText.setText(String.valueOf(empleados.getSiguienteID()));
        nombreText.setText("");
        puestoText.setText("");
        salarioText.setText("");
        tablaEmpleados.getSelectionModel().clearSelection();
        nombreText.requestFocus();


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

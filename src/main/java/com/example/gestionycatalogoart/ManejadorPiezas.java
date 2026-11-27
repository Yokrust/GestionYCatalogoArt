package com.example.gestionycatalogoart;

import java.io.*;
import java.util.ArrayList;

public class ManejadorPiezas {
    //Clase para administrar las fucniones crud en una ArrayList

    private ArrayList<Empleado> empleados;
    private int siguienteID; //Contador global de IDs
    private static final String ARCHIVO_CSV = "empleados.csv";

    public ManejadorPiezas() {
        empleados = new ArrayList<>();
        siguienteID = 1;
        cargarCSV();
    }

    //metodo para insertar valores
    public void insertar(String nombre, String puesto, Double salario) {
        validarDatos(nombre, puesto, salario); // NUEVO: valida antes de agregar
        empleados.add(new Empleado(siguienteID, nombre, puesto, salario));
        siguienteID++;
        guardarCSV();
    }

    //metodo para leer los valores
    public ArrayList<Empleado> getListaEmpleados() {
        cargarCSV();
        return empleados;
    }

    //metodo para actualizar un empleado
    // CAMBIO: ahora es void. Si el empleado no existe lanza una excepción en vez de devolver false.
    public boolean actualizar(int id, String nuevoNombre, String nuevoPuesto, Double nuevoSalario) {
        validarDatos(nuevoNombre, nuevoPuesto, nuevoSalario); // NUEVO
        Empleado empleado = buscarPorId(id); // CAMBIO: antes era empleados.get(id-1)
        if (empleado != null) {
            empleado.setNombre(nuevoNombre);
            empleado.setPuesto(nuevoPuesto);
            empleado.setSalario(nuevoSalario);

            guardarCSV();
            //Actualizado
        } else {
            throw new IllegalStateException("No existe el empleado con el id: " + id);
        }
        return false;
    }

    //metodo para borrar un empleado
    public boolean eliminar(int id) {
        Empleado empleado = buscarPorId(id);
        if (empleado != null) {
            empleados.remove(empleado);

            guardarCSV();

            return true; //Eliminado
        }
        return false; //No se encontro
    }

    public  Empleado buscarPorId(int id) {
        // CAMBIO: se quitó cargarCSV() de aquí (ver explicación abajo en el chat)
        for (Empleado empleado : empleados) {
            if (empleado.getId() == id) {
                return empleado;
            }
        }
        return null;
    }

    //metodo para saber si arrayList esta vacio
    public boolean estaVacio(){
        cargarCSV();
        return empleados.isEmpty();
    }

    private void guardarCSV(){
        PrintWriter writer = null;
        try{
            writer = new PrintWriter(new FileWriter(ARCHIVO_CSV));

            //Encabezado
            writer.println("id,nombre,puesto,salario");
            //cuerpo
            for(Empleado empleado : empleados){
                writer.println(
                        empleado.getId() + ","+
                                empleado.getNombre() + ","+
                                empleado.getPuesto() + ","+
                                empleado.getSalario()
                );
                /* writer.println(String.join(",",
                        String.valueOf(empleado.getId()),
                        empleado.getNombre(),
                        empleado.getPuesto(),
                        String.valueOf(empleado.getSalario())
                        )); */
            }
        } catch (IOException e){
            System.out.println("Error al guardar CSV: " + e.getMessage());
        } finally{
            if (writer != null){
                writer.close();
            }
        }
    }

    private void cargarCSV(){
        File archivo = new File(ARCHIVO_CSV);
        if(!archivo.exists())return;

        empleados.clear();
        siguienteID = 1;

        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO_CSV))) {
            String linea;
            boolean encabezado = true;
            while ((linea = br.readLine()) != null) { //Si hay datos
                if  (encabezado) {
                    encabezado = false;
                    continue;
                }
                String[] columnas = linea.split(",");
                int id = Integer.parseInt(columnas[0]);
                empleados.add(new Empleado(
                        id,
                        columnas[1],
                        columnas[2],
                        Double.parseDouble(columnas[3])
                ));
                if (id >= siguienteID){
                    siguienteID = id+1;
                }
            }
        } catch (IOException e){
            e.printStackTrace();
        }

    }

    public int getSiguienteID(){
        return siguienteID;
    }

    // NUEVO: revisa que los datos sean válidos antes de insertar o actualizar
    private void validarDatos(String nombre, String puesto, Double salario) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }

        if (puesto == null || puesto.trim().isEmpty()) {
            throw new IllegalArgumentException("El puesto no puede estar vacio.");
        }

        if (salario <= 0) {
            throw new IllegalArgumentException("El salario tiene que ser mayor a 0.");
        }
    }
}
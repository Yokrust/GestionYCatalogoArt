package com.example.gestionycatalogoart.controlador;

import com.example.gestionycatalogoart.modelo.Usuario;

public class Sesion {

    private static Usuario usuario;

    public static void iniciar(Usuario usuarioActual) {
        usuario = usuarioActual;
    }

    public static int getIdUsuario() {
        return usuario == null ? -1 : usuario.getIdUsuario();
    }

    public static boolean esAdministrador() {
        return usuario != null && usuario.esAdministrador();
    }
}
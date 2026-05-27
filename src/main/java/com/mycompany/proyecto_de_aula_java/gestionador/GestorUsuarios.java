 package com.mycompany.proyecto_de_aula_java.gestionador;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GestorUsuarios {

    // Ruta dentro del proyecto — siempre accesible
    private static final String DIR     = System.getProperty("user.home")
                                          + File.separator + "FinanzasApp";
    private static final String ARCHIVO = DIR + File.separator + "usuarios.dat";

    private List<Usuario> usuarios;

    public GestorUsuarios() {
        // Crear carpeta si no existe
        File carpeta = new File(DIR);
        if (!carpeta.exists()) carpeta.mkdirs();
        usuarios = cargar();
    }

    public void registrar(Usuario u) {
        usuarios.add(u);
        guardar();
    }

    public Usuario buscarPorEmail(String email) {
        for (Usuario u : usuarios)
            if (u.getEmail().trim().equalsIgnoreCase(email.trim())) return u;
        return null;
    }

    public void guardar() {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            oos.writeObject(usuarios);
        } catch (IOException e) {
            System.err.println("Error al guardar usuarios: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Usuario> cargar() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(f))) {
            return (List<Usuario>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Error al cargar usuarios: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}

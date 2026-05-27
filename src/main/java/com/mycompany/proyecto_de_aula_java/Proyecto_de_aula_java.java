package com.mycompany.proyecto_de_aula_java;
import com.mycompany.proyecto_de_aula_java.Swing.*;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import javax.swing.SwingUtilities;

public class Proyecto_de_aula_java {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

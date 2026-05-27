package com.mycompany.proyecto_de_aula_java.Swing;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    // ── Campos de login ──────────────────────────────────────────────────────
    private JTextField     txtEmail = new JTextField(22);
    private JPasswordField txtClave = new JPasswordField(22);

    // ── Campos de registro ───────────────────────────────────────────────────
    private JTextField     txtRegNombre = new JTextField(22);
    private JTextField     txtRegEmail  = new JTextField(22);
    private JPasswordField txtRegClave  = new JPasswordField(22);
    private JPasswordField txtRegClave2 = new JPasswordField(22);

    // ── CardLayout para alternar paneles ─────────────────────────────────────
    private CardLayout cards     = new CardLayout();
    private JPanel     cardPanel = new JPanel(cards);

    private GestorUsuarios gestor = new GestorUsuarios();

    public LoginFrame() {
        setTitle("Control de Finanzas");
        setSize(430, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardPanel.add(construirLogin(),    "LOGIN");
        cardPanel.add(construirRegistro(), "REGISTRO");
        add(cardPanel);
    }

    // ── Panel LOGIN ──────────────────────────────────────────────────────────
    private JPanel construirLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(30, 50, 30, 50));

        GridBagConstraints g = new GridBagConstraints();
        g.insets    = new Insets(8, 4, 8, 4);
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.gridwidth = 2;

        // Titulo
        JLabel titulo = new JLabel("Control de Finanzas", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setForeground(new Color(34, 139, 34));
        g.gridx=0; g.gridy=0; p.add(titulo, g);

        JLabel sub = new JLabel("Inicia sesion para continuar", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 12));
        sub.setForeground(Color.GRAY);
        g.gridy=1; p.add(sub, g);

        // Separador
        g.gridy=2; p.add(new JSeparator(), g);

        // Campos — gridwidth=1 para etiqueta y campo en la misma fila
        g.gridwidth=1;
        g.gridx=0; g.gridy=3; p.add(etiqueta("Email:"), g);
        g.gridx=1;             p.add(txtEmail, g);

        g.gridx=0; g.gridy=4; p.add(etiqueta("Contraseña:"), g);
        g.gridx=1;             p.add(txtClave, g);

        // Boton login
        JButton btnLogin = new JButton("Iniciar sesion");
        btnLogin.setBackground(new Color(34, 139, 34));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridx=0; g.gridy=5; g.gridwidth=2;
        p.add(btnLogin, g);

        // Boton ir a registro
        JButton btnIrReg = new JButton("No tengo cuenta — hola");
        btnIrReg.setFont(new Font("Arial", Font.PLAIN, 11));
        btnIrReg.setBorderPainted(false);
        btnIrReg.setBackground(Color.WHITE);
        btnIrReg.setForeground(new Color(0, 100, 200));
        btnIrReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridy=6; p.add(btnIrReg, g);

        // Eventos
        btnLogin.addActionListener(e  -> hacerLogin());
        txtClave.addActionListener(e  -> hacerLogin());
        btnIrReg.addActionListener(e  -> {
            limpiarRegistro();
            cards.show(cardPanel, "REGISTRO");
        });

        return p;
    }

    // ── Panel REGISTRO ───────────────────────────────────────────────────────
    private JPanel construirRegistro() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(25, 50, 25, 50));

        GridBagConstraints g = new GridBagConstraints();
        g.insets    = new Insets(7, 4, 7, 4);
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.gridwidth = 2;

        JLabel titulo = new JLabel("Crear cuenta nueva", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(new Color(34, 139, 34));
        g.gridx=0; g.gridy=0; p.add(titulo, g);

        g.gridy=1; p.add(new JSeparator(), g);

        g.gridwidth=1;
        g.gridx=0; g.gridy=2; p.add(etiqueta("Nombre:"), g);
        g.gridx=1;             p.add(txtRegNombre, g);

        g.gridx=0; g.gridy=3; p.add(etiqueta("Email:"), g);
        g.gridx=1;             p.add(txtRegEmail, g);

        g.gridx=0; g.gridy=4; p.add(etiqueta("Contraseña:"), g);
        g.gridx=1;             p.add(txtRegClave, g);

        g.gridx=0; g.gridy=5; p.add(etiqueta("Confirmar:"), g);
        g.gridx=1;             p.add(txtRegClave2, g);

        JButton btnReg = new JButton("Crear cuenta");
        btnReg.setBackground(new Color(34, 139, 34));
        btnReg.setForeground(Color.WHITE);
        btnReg.setFont(new Font("Arial", Font.BOLD, 13));
        btnReg.setFocusPainted(false);
        btnReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridx=0; g.gridy=6; g.gridwidth=2; p.add(btnReg, g);

        JButton btnVolver = new JButton("Ya tengo cuenta — Iniciar sesion");
        btnVolver.setFont(new Font("Arial", Font.PLAIN, 11));
        btnVolver.setBorderPainted(false);
        btnVolver.setBackground(Color.WHITE);
        btnVolver.setForeground(new Color(0, 100, 200));
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridy=7; p.add(btnVolver, g);

        btnReg.addActionListener(e    -> hacerRegistro());
        btnVolver.addActionListener(e -> cards.show(cardPanel, "LOGIN"));

        return p;
    }

    // ── Logica LOGIN ─────────────────────────────────────────────────────────
    private void hacerLogin() {
        String email = txtEmail.getText().trim();
        String clave = new String(txtClave.getPassword()).trim();

        if (email.isEmpty() || clave.isEmpty()) {
            mostrarError("Completa el email y la contraseña.");
            return;
        }

        Usuario u = gestor.buscarPorEmail(email);
        if (u == null) {
            mostrarError("No existe una cuenta con ese email.\nPuedes registrarte abajo.");
            return;
        }
        if (!u.getContrasena().equals(clave)) {
            mostrarError("Contraseña incorrecta.");
            return;
        }

        dispose();
        new MainFrame(u, gestor).setVisible(true);
    }

    // ── Logica REGISTRO ──────────────────────────────────────────────────────
    private void hacerRegistro() {
        String nombre = txtRegNombre.getText().trim();
        String email  = txtRegEmail.getText().trim();
        String clave  = new String(txtRegClave.getPassword()).trim();
        String clave2 = new String(txtRegClave2.getPassword()).trim();

        if (nombre.isEmpty()) { mostrarError("El nombre es obligatorio."); return; }
        if (email.isEmpty())  { mostrarError("El email es obligatorio.");  return; }
        if (!email.contains("@")) { mostrarError("El email no es valido."); return; }
        if (clave.isEmpty())  { mostrarError("La contraseña es obligatoria."); return; }
        if (clave.length() < 6) {
            mostrarError("La contraseña debe tener al menos 6 caracteres."); return;
        }
        if (!clave.equals(clave2)) {
            mostrarError("Las contraseñas no coinciden."); return;
        }
        if (gestor.buscarPorEmail(email) != null) {
            mostrarError("Ese email ya esta registrado."); return;
        }

        gestor.registrar(new Usuario(nombre, email, clave));
        JOptionPane.showMessageDialog(this,
                "Cuenta creada correctamente.\nAhora puedes iniciar sesion.",
                "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
        limpiarRegistro();
        cards.show(cardPanel, "LOGIN");
    }

    // ── Utilidades ───────────────────────────────────────────────────────────
    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        return l;
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg,
                "Atencion", JOptionPane.WARNING_MESSAGE);
    }

    private void limpiarRegistro() {
        txtRegNombre.setText("");
        txtRegEmail.setText("");
        txtRegClave.setText("");
        txtRegClave2.setText("");
    }
}

package com.mycompany.proyecto_de_aula_java.Swing;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private Usuario        usuario;
    private GestorUsuarios gestor;

    private MovimientosPanel panelMovimientos;
    private AgregarPanel     panelAgregar;
    private ResumenPanel     panelResumen;
    private JLabel           lblSaldoHeader;

    public MainFrame(Usuario usuario, GestorUsuarios gestor) {
        this.usuario = usuario;
        this.gestor  = gestor;

        setTitle("Control de Finanzas — " + usuario.getNombre());
        setSize(820, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);

        add(construirHeader(), BorderLayout.NORTH);

        panelMovimientos = new MovimientosPanel(usuario,gestor,this);
        panelAgregar     = new AgregarPanel(usuario, gestor, this);
        panelResumen     = new ResumenPanel(usuario);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));
        tabs.addTab("  Movimientos", panelMovimientos);
        tabs.addTab("  Agregar",     panelAgregar);
        tabs.addTab("  Resumen",     panelResumen);

        add(tabs, BorderLayout.CENTER);
    }

    /** Llamado desde AgregarPanel cuando se guarda un movimiento nuevo */
    public void refrescar() {
        panelMovimientos.recargar();
        panelResumen.recargar();
        // Actualizar saldo en el header
        lblSaldoHeader.setText("Saldo: $"
                + String.format("%.2f", usuario.calcularSaldo()));
    }

    private JPanel construirHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(34, 139, 34));
        h.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel titulo = new JLabel("  Control de Finanzas");
        titulo.setFont(new Font("Arial", Font.BOLD, 17));
        titulo.setForeground(Color.WHITE);

        lblSaldoHeader = new JLabel("Saldo: $"
                + String.format("%.2f", usuario.calcularSaldo()));
        lblSaldoHeader.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSaldoHeader.setForeground(new Color(210, 255, 210));

        JLabel bienvenida = new JLabel("Hola, " + usuario.getNombre());
        bienvenida.setFont(new Font("Arial", Font.PLAIN, 12));
        bienvenida.setForeground(new Color(210, 255, 210));

        JButton btnSalir = new JButton("Cerrar sesion");
        btnSalir.setBackground(new Color(160, 30, 30));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel izq = new JPanel(new GridLayout(3, 1));
        izq.setOpaque(false);
        izq.add(titulo);
        izq.add(bienvenida);
        izq.add(lblSaldoHeader);

        h.add(izq,      BorderLayout.WEST);
        h.add(btnSalir, BorderLayout.EAST);
        return h;
    }
}

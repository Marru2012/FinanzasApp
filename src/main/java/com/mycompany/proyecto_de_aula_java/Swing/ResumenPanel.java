package com.mycompany.proyecto_de_aula_java.Swing;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import com.mycompany.proyecto_de_aula_java.movimientos.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ResumenPanel extends JPanel {

    private Usuario usuario;
    private JLabel  lblIngresos = new JLabel();
    private JLabel  lblGastos   = new JLabel();
    private JLabel  lblSaldo    = new JLabel();
    private JLabel  lblCantidad = new JLabel();

    public ResumenPanel(Usuario usuario) {
        this.usuario = usuario;
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 80, 30, 80));

        GridBagConstraints g = new GridBagConstraints();
        g.insets    = new Insets(12, 8, 12, 8);
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.gridwidth = 1;

        JLabel titulo = new JLabel("Resumen financiero", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(new Color(34, 139, 34));
        g.gridx=0; g.gridy=0; add(titulo, g);

        g.gridy=1; add(new JSeparator(), g);

        // Tarjetas de resumen
        lblIngresos.setFont(new Font("Arial", Font.BOLD, 16));
        lblGastos.setFont(new Font("Arial", Font.BOLD, 16));
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 18));
        lblCantidad.setFont(new Font("Arial", Font.PLAIN, 13));
        lblCantidad.setForeground(Color.GRAY);

        g.gridy=2; add(lblIngresos, g);
        g.gridy=3; add(lblGastos,   g);
        g.gridy=4; add(new JSeparator(), g);
        g.gridy=5; add(lblSaldo,    g);
        g.gridy=6; add(lblCantidad, g);

        // Boton grafica
        JButton btnGrafica = new JButton("📊  Ver grafica comparativa");
        btnGrafica.setBackground(new Color(0, 90, 170));
        btnGrafica.setForeground(Color.WHITE);
        btnGrafica.setFont(new Font("Arial", Font.BOLD, 13));
        btnGrafica.setFocusPainted(false);
        btnGrafica.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGrafica.addActionListener(e -> verGrafica());
        g.gridy=7; add(btnGrafica, g);

        recargar();
    }

    public void recargar() {
        double totalIngresos = 0;
        double totalGastos   = 0;
        int    cantMovs      = usuario.getMovimientos().size();

        for (Transaccion t : usuario.getMovimientos()) {
            if (t instanceof Ingreso) totalIngresos += t.getMonto();
            else                      totalGastos   += t.getMonto();
        }

        double saldo = totalIngresos - totalGastos;

        lblIngresos.setText("Total ingresos:   $"
                + String.format("%.2f", totalIngresos));
        lblIngresos.setForeground(new Color(0, 120, 0));

        lblGastos.setText("Total gastos:       $"
                + String.format("%.2f", totalGastos));
        lblGastos.setForeground(new Color(160, 0, 0));

        lblSaldo.setText("Saldo actual:       $"
                + String.format("%.2f", saldo));
        lblSaldo.setForeground(saldo >= 0
                ? new Color(0, 120, 0)
                : new Color(160, 0, 0));

        lblCantidad.setText("Total de movimientos registrados: " + cantMovs);
    }

    private void verGrafica() {
        if (usuario.getMovimientos().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay movimientos para mostrar.\nAgrega ingresos o gastos primero.",
                    "Sin datos", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Double> ingresos  = new ArrayList<>();
        List<Double> gastos    = new ArrayList<>();
        List<String> etiquetas = new ArrayList<>();

        for (Transaccion t : usuario.getMovimientos()) {
            if (t instanceof Ingreso) {
                ingresos.add(t.getMonto());
                gastos.add(0.0);
            } else {
                gastos.add(t.getMonto());
                ingresos.add(0.0);
            }
            etiquetas.add(t.getDescripcion());
        }

        GraficoUtil.mostrarGrafica(ingresos, gastos, etiquetas);
    }
}

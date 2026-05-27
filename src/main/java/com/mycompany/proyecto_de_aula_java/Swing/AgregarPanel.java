/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_de_aula_java.Swing;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import com.mycompany.proyecto_de_aula_java.movimientos.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AgregarPanel extends JPanel {

    private Usuario        usuario;
    private GestorUsuarios gestor;
    private MainFrame      ventana;

    private JComboBox<String> cbTipo       = new JComboBox<>(new String[]{"GASTO", "INGRESO"});
    private JComboBox <String>cbCategorias = new JComboBox<>();
    private JTextField        txtDesc      = new JTextField(22);
    private JTextField        txtMonto     = new JTextField(12);
    private JTextField        txtCategoria = new JTextField(18);
    private JTextField        txtFecha     = new JTextField(12);

    public AgregarPanel(Usuario usuario, GestorUsuarios gestor, MainFrame ventana) {
        this.usuario = usuario;
        this.gestor  = gestor;
        this.ventana = ventana;

        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(30, 80, 30, 80));

        GridBagConstraints g = new GridBagConstraints();
        g.insets    = new Insets(9, 6, 9, 6);
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.gridwidth = 2;

        JLabel titulo = new JLabel("Registrar movimiento", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(new Color(34, 139, 34));
        g.gridx=0; g.gridy=0; add(titulo, g);

        g.gridy=1; add(new JSeparator(), g);

        // Campos
        g.gridwidth=1;
        fila("Tipo:",         cbTipo,       g, 2);
        fila("Descripcion:",  txtDesc,       g, 3);
        fila("Monto ($):",    txtMonto,      g, 4);
        fila("Categoria:",    cbCategorias,  g, 5);
        fila("Fecha:",        txtFecha,      g, 6);

        // Fecha de hoy por defecto
        txtFecha.setText(java.time.LocalDate.now().toString());
        
       
        
        
                

        // Botones
        JButton btnGuardar = new JButton("✅  Guardar movimiento");
        btnGuardar.setBackground(new Color(34, 139, 34));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 13));
        btnGuardar.setFocusPainted(false);
        btnGuardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnLimpiar = new JButton("Limpiar campos");
        btnLimpiar.setFocusPainted(false);

        g.gridx=0; g.gridy=7; g.gridwidth=2; add(btnGuardar, g);
        g.gridy=8;                             add(btnLimpiar, g);

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
        cbTipo.addActionListener(e -> actualizarCategorias());
        
    }

    private void fila(String label, JComponent campo, GridBagConstraints g, int fila) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        g.gridx=0; g.gridy=fila; add(lbl,   g);
        g.gridx=1;               add(campo,  g);
    }
   
    private void guardar() {
        String tipo  = (String) cbTipo.getSelectedItem();
        String desc  = txtDesc.getText().trim();
        String cat   = (String)cbCategorias.getSelectedItem();
        String fecha = txtFecha.getText().trim();
        String montoTxt = txtMonto.getText().trim();

        // Validaciones
        if(tipo== null){
            error("Selecciona un tipo de movimiento");
            return;
        }
        if (desc.isEmpty()){ 
            error("La descripcion es obligatoria.");  
            return; 
        }
        if (montoTxt.isEmpty()){ 
            error("El monto es obligatorio.");        
            return; 
        }
        if (cat==null||cat.trim().isEmpty()) {
            error("La categoria es obligatoria.");
            return;
        }
        //Validaciones de fecha
        if(!ValidarMovimientos.validarFecha(fecha)){
        return;
    }
          //utilizando laa nuevos metodos de la clase validarMovimientos
              Double montoValidado = ValidarMovimientos.validarMonto(montoTxt);
              if (montoValidado == null) {
                  return;
              }
              double monto = montoValidado;
       
        
        // Crear el objeto correcto — POLIMORFISMO
        Transaccion t;
        if ("GASTO".equals(tipo))  t = new Gasto(desc, monto, cat, fecha);
        else                        t = new Ingreso(desc, monto, cat, fecha);

        usuario.agregarMovimiento(t);
        gestor.guardar();

        JOptionPane.showMessageDialog(this,
                tipo + " de $" + String.format("%.2f", monto)
                + " guardado correctamente.",
                "Guardado", JOptionPane.INFORMATION_MESSAGE);

        limpiar();
        ventana.refrescar();
    }
    //categorias predefinidas para no tener desoden con demasiadas categorias
    public void actualizarCategorias(){
        
        String tipo=(String)cbTipo.getSelectedItem();
        
        cbCategorias.removeAllItems();
        
        for (String categoria : ValidarMovimientos.categoriasPorTipo(tipo)) {
        cbCategorias.addItem(categoria);
    }
        

    }

    private void limpiar() {
        txtDesc.setText("");
        txtMonto.setText("");
        txtCategoria.setText("");
        txtFecha.setText(java.time.LocalDate.now().toString());
        cbTipo.setSelectedIndex(0);
        txtDesc.requestFocus();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg,
                "Datos incompletos", JOptionPane.WARNING_MESSAGE);
    }
}


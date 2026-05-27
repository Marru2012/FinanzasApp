package com.mycompany.proyecto_de_aula_java.Swing;
import com.mycompany.proyecto_de_aula_java.gestionador.*;
import com.mycompany.proyecto_de_aula_java.movimientos.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MovimientosPanel extends JPanel {

    private Usuario usuario;
    private MainFrame ventana;
    private GestorUsuarios gestor;
   
    
    private DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Tipo", "Descripcion", "Categoria", "Monto", "Fecha"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable tabla = new JTable(modelo);
    private JButton btnEliminar= new JButton("Eliminar");
    //agrgando boton de editacion para editar algun movimiento
    private JButton btnEditar=new JButton("Editar");
     //agregando combobox para filtrar movimientos
        JComboBox<String> cbFiltro=new JComboBox<>(new String[]{"Todos","Ingresos","Gastos"});
        //flitra por busqueda escrita
     private JTextField txtBuscar=new JTextField(14);
     //comenzaremos a guardar los indices
     private java.util.List<Integer> indicesMostrados = new java.util.ArrayList<>();

    public MovimientosPanel(Usuario usuario,GestorUsuarios gestor,MainFrame ventana ) {
        this.usuario= usuario;
        this.gestor= gestor;
        this.ventana= ventana;
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        // Estilo de la tabla
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(34, 139, 34));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setSelectionBackground(new Color(200, 240, 200));
        tabla.setGridColor(new Color(220, 220, 220));
        tabla.setShowVerticalLines(false);

        // Colorear filas segun tipo (INGRESO = verde, GASTO = rojo)se ven melas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, val, sel, focus, row, col);
                String tipo = (String) modelo.getValueAt(row, 0);
                if (!sel) {
                    if ("INGRESO".equals(tipo)) {
                        c.setBackground(new Color(240, 255, 240));
                        c.setForeground(new Color(0, 100, 0));
                    } else {
                        c.setBackground(new Color(255, 242, 242));
                        c.setForeground(new Color(150, 0, 0));
                    }
                }
                return c;
            }
        });

        JLabel titulo = new JLabel("Historial de movimientos");
        titulo.setFont(new Font("Arial", Font.BOLD, 15));
        titulo.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton btnRefrescar = new JButton("🔄 Actualizar");
        btnRefrescar.addActionListener(e -> recargar());

        JPanel norte = new JPanel(new BorderLayout());
        norte.setBackground(Color.WHITE);
        norte.add(titulo,       BorderLayout.WEST);
        norte.add(btnRefrescar, BorderLayout.EAST);
        add(norte,                   BorderLayout.NORTH);
        add(new JScrollPane(tabla),  BorderLayout.CENTER);
        
       
       
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.setBackground(Color.WHITE);
        acciones.add(new JLabel("Ver"));
        acciones.add(cbFiltro);
        acciones.add(new JLabel("Buscar:"));
        acciones.add(txtBuscar);
        acciones.add(btnEditar);
        acciones.add(btnEliminar);
        acciones.add(btnRefrescar);
        norte.add(acciones, BorderLayout.EAST);
        
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        cbFiltro.addActionListener(e -> recargar());
        btnEditar.addActionListener(e -> editarSeleccionado());
        
        txtBuscar.getDocument().addDocumentListener(new DocumentListener(){
           //metodos para la busqueda de movimientos
            public void insertUpdate(DocumentEvent e){
              recargar();  
            }
            
            public void removeUpdate(DocumentEvent e){
                recargar();
            }
          
            public void changedUpdate(DocumentEvent e){
                recargar();
            }
        });
        
        recargar();
    }

    public void eliminarSeleccionado(){
        int fila=tabla.getSelectedRow();
        
        if(fila== -1){
            JOptionPane.showMessageDialog(this,
                    "Seleccione un movimiento primero",
                    "Sin seleccion",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirmar=JOptionPane.showConfirmDialog(this, 
                "Seguro que quiere eliminar este movimiento",
                "Confirma eliminacion",
                JOptionPane.YES_NO_OPTION);
        
        if(confirmar!=JOptionPane.YES_OPTION){
            return;
        }
        int indiceReal = indicesMostrados.get(fila);
        usuario.getMovimientos().remove(indiceReal);
        gestor.guardar();
        ventana.refrescar();
    }
    
    //nuevo metodo para escoger movimiento a editar
    public void editarSeleccionado(){
        int fila=tabla.getSelectedRow();
        
        
        if(fila==-1){
            JOptionPane.showMessageDialog(this,"Seleccione un movimiento primero", 
                    "Sin eleccion",JOptionPane.WARNING_MESSAGE);
            return;
    }
        
        int confirmar=JOptionPane.showConfirmDialog(this,
                "Seguro que quiere escoger este movimiento",
                "Confirme accion",JOptionPane.YES_NO_OPTION);
        
        if(confirmar!=JOptionPane.YES_OPTION){
            
            return; 
        }
        int indiceReal = indicesMostrados.get(fila);
        Transaccion actual = usuario.getMovimientos().get(indiceReal);
        
        JComboBox<String> cbTipoEditar=new JComboBox<>(new String[]{
            "GASTO","INGRESO"
        });
        cbTipoEditar.setSelectedItem(actual.getTipo());
    
        //Creacion de la combobox y llamar nuevos metodos para llenarla
        JComboBox<String> cbCategoriaEditar = new JComboBox<>();
        ValidarMovimientos.cargarCategorias(cbCategoriaEditar, actual.getTipo());
        cbCategoriaEditar.setSelectedItem(actual.getCategoria());
        
        cbTipoEditar.addActionListener(e -> {
            String tipoSeleccionado = (String) cbTipoEditar.getSelectedItem();
    ValidarMovimientos.cargarCategorias(cbCategoriaEditar, tipoSeleccionado);
        });
        
        
        JTextField txtDescEditar= new JTextField(actual.getDescripcion(),20);
        JTextField txtMontoEditar= new JTextField(String.valueOf(actual.getMonto()),12);
        JTextField txtFechEditar= new JTextField(actual.getFecha(),12);
        
        JPanel formulario = new JPanel(new GridLayout(5,2,8,8));
        formulario.add(new JLabel("Tipo:"));
        formulario.add(cbTipoEditar);
        formulario.add(new JLabel("Descripcion:"));
        formulario.add(txtDescEditar);
        formulario.add(new JLabel("Monto:"));
        formulario.add(txtMontoEditar);
        formulario.add(new JLabel("Categoria:"));
        formulario.add(cbCategoriaEditar);
        formulario.add(new JLabel("Fecha:"));
        formulario.add(txtFechEditar);
        
        int opcion=JOptionPane.showConfirmDialog(this,
                formulario,
                "Editar movimiento",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        
        if(opcion!=JOptionPane.OK_OPTION){
            return;
        }
        
        String tipo=(String)cbTipoEditar.getSelectedItem();
        String descripcion=txtDescEditar.getText().trim();
        String montoTxt=txtMontoEditar.getText().trim();
        String categoria=(String)cbCategoriaEditar.getSelectedItem();
        String fecha=txtFechEditar.getText().trim();
        
            if (tipo == null) {
        JOptionPane.showMessageDialog(this, "Seleccione un tipo.");
        return;
    }

    if (descripcion.isEmpty() || montoTxt.isEmpty()
            || categoria == null || categoria.isEmpty() || fecha.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Complete todos los campos.");
        return;
    }
    //utilizando la nueva clase ValidarMovimiento
    if(!ValidarMovimientos.validarFecha(fecha)){
        return;
    }
    //utilizando laa nuevos metodos de la clase validarMovimientos
    Double montoValidado = ValidarMovimientos.validarMonto(montoTxt);
    if (montoValidado == null) {
        return;
    }
    double monto = montoValidado;
   

    Transaccion editado;

    if ("GASTO".equals(tipo)) {
        editado = new Gasto(descripcion, monto, categoria, fecha);
    } else if ("INGRESO".equals(tipo)) {
        editado = new Ingreso(descripcion, monto, categoria, fecha);
    } else {
        JOptionPane.showMessageDialog(this, "Tipo no valido.");
        return;
    }

    usuario.getMovimientos().set(indiceReal, editado);
    gestor.guardar();
    ventana.refrescar();
            
    }
    

    public void recargar() {
        modelo.setRowCount(0);
         indicesMostrados.clear();
        String busqueda=txtBuscar.getText().trim().toLowerCase();
        
        
        String filtro = (String) cbFiltro.getSelectedItem(); 
       
        for (int i = 0; i < usuario.getMovimientos().size(); i++) {
        Transaccion t = usuario.getMovimientos().get(i);
            
            if("Ingresos".equals(filtro)&& !(t instanceof Ingreso)){
                continue;
            }
            if("Gastos".equals(filtro)&& !(t instanceof Gasto)){
                continue;
            }
            String descripcion=t.getDescripcion().toLowerCase();
            String categoria=t.getCategoria().toLowerCase();
            

            //Condicion que valide que si no esta el movimiento pues que no lo muestre
            if(!busqueda.isEmpty()
                    &&!descripcion.contains(busqueda)
                    &&!categoria.contains(busqueda)){
                continue;
            }
            indicesMostrados.add(i);
           
            
             String monto=(t instanceof Ingreso ? "+":"-")+"$"
                     + String.format("%.2f",t.getMonto());
            modelo.addRow(new Object[]{
                t.getTipo(),
                t.getDescripcion(),
                t.getCategoria(),
                monto,
                t.getFecha()
            });
            
        }
        

        
        }

    }

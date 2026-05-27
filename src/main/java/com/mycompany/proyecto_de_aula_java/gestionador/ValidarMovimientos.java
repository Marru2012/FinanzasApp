/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyecto_de_aula_java.gestionador;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
/**
 *
 * @author Dell
 */
public class ValidarMovimientos {
    //Las combox tambien se vuelven portatil y versatiles
    public static String[] categoriasPorTipo(String tipo) {
    if ("GASTO".equals(tipo)) {
        return new String[]{
            "Alimentacion",
            "Transporte",
            "Salud",
            "Servicio y pagos",
            "Personales",
            "Entretenimiento",
            "Otro gastos"
        };
    }

    if ("INGRESO".equals(tipo)) {
        return new String[]{
            "Trabajo",
            "Negocios",
            "Ayudas",
            "Inverciones",
            "Otro ingresos"
        };
    }

    return new String[]{"Otro"};
}
    public static void cargarCategorias(JComboBox<String> combo, String tipo) {
     combo.removeAllItems();

    for (String categoria : categoriasPorTipo(tipo)) {
        combo.addItem(categoria);
    }
}
    
    //mejora pasamos a convertir los validadore en portatiles para utlizarlo
    //donde se requiera
    public static boolean validarFecha(String fecha){
        
        
        if (fecha == null || fecha.trim().isEmpty()) {
        JOptionPane.showMessageDialog(null,
                "La fecha es obligatoria",
                "Dato invalido",
                JOptionPane.WARNING_MESSAGE);
        return false;
    }
        fecha=fecha.trim();
        
        LocalDate fechaMovimiento;
        try{
            fechaMovimiento=LocalDate.parse(fecha);
                }catch(DateTimeParseException ex){
            JOptionPane.showMessageDialog(null,
                    "La fecha debe tener el formato AAAA-MM-DD.\nEjemplo:2026-05-09",
                    "Dato invalido",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
            if(fechaMovimiento.getYear()<=0){
                JOptionPane.showMessageDialog(null, 
                        "La fecha debe ser mayor a 0", 
                        "Dato invalido",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if(fechaMovimiento.isAfter(LocalDate.now())){
                  JOptionPane.showMessageDialog(null,
                "La fecha no puede ser futura.",
                "Dato invalido",
                JOptionPane.WARNING_MESSAGE);
        return false;
            }
            return true;
    }
    public static Double validarMonto(String montoTxt){
        
        if (montoTxt == null || montoTxt.trim().isEmpty()) {
        JOptionPane.showMessageDialog(null,
                "El monto es obligatorio",
                "Dato invalido",
                JOptionPane.WARNING_MESSAGE);
        return null;
    }
        try{
            double monto= Double.parseDouble(montoTxt);
            
            if(monto<=0){
                JOptionPane.showMessageDialog(null,
                    "El monto debe ser un numero positivo.",
                    "Dato invalido",
                    JOptionPane.WARNING_MESSAGE);
            return null;
            }
            return monto;
            
        }catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(null,
                "El monto debe ser numerico.\nEjemplo: 50000.00",
                "Dato invalido",
                JOptionPane.WARNING_MESSAGE);
        return null;        
        
        }    
        
    }
    
}

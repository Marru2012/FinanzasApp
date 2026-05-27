
package com.mycompany.proyecto_de_aula_java.movimientos;
public class Ingreso extends Transaccion {
    private static final long serialVersionUID = 1L;

    public Ingreso(String descripcion, double monto, String categoria, String fecha) {
        super(descripcion, monto, categoria, fecha);
    }

    @Override
    public String getTipo() { return "INGRESO"; }
}

package com.mycompany.proyecto_de_aula_java.movimientos;

import java.io.Serializable;

public abstract class Transaccion implements Serializable {
    private static final long serialVersionUID = 1L;

    private String descripcion;
    private double monto;
    private String categoria;
    private String fecha;

    public Transaccion(String descripcion, double monto, String categoria, String fecha) {
        this.descripcion = descripcion;
        this.monto       = monto;
        this.categoria   = categoria;
        this.fecha       = fecha;
    }

    public abstract String getTipo();

    public String getDescripcion() { return descripcion; }
    public double getMonto()       { return monto; }
    public String getCategoria()   { return categoria; }
    public String getFecha()       { return fecha; }

    @Override
    public String toString() {
        return getTipo() + " | " + descripcion
               + " | $" + String.format("%.2f", monto)
               + " | " + categoria + " | " + fecha;
    }
}

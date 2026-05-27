package com.mycompany.proyecto_de_aula_java.gestionador;
import com.mycompany.proyecto_de_aula_java.movimientos.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String email;
    private String contrasena;
    private List<Transaccion> movimientos;

    public Usuario(String nombre, String email, String contrasena) {
        this.nombre      = nombre;
        this.email       = email;
        this.contrasena  = contrasena;
        this.movimientos = new ArrayList<>();
    }

    public void agregarMovimiento(Transaccion t) {
        movimientos.add(t);
    }

    public double calcularSaldo() {
        double saldo = 0;
        for (Transaccion t : movimientos) {
            if (t instanceof Ingreso) saldo += t.getMonto();
            else                      saldo -= t.getMonto();
        }
        return saldo;
    }

    public List<Transaccion> getMovimientos() { return movimientos; }
    public String getNombre()                 { return nombre; }
    public String getEmail()                  { return email; }
    public String getContrasena()             { return contrasena; }
}

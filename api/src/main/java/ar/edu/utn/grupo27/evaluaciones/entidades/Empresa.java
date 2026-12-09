package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Empresa {
    private int idEmpresa;
    private final String nombre;
    private boolean activa;

    public Empresa(int idEmpresa, String nombre, boolean activa) {
        this.idEmpresa = Dominio.id(idEmpresa);
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.activa = activa;
    }

    public void asignarId(int id) { if (idEmpresa != 0) throw new IllegalStateException("Id ya asignado"); idEmpresa = Dominio.positivo(id,"id"); }
    public int getIdEmpresa() { return idEmpresa; }
    public String getNombre() { return nombre; }
    public boolean isActiva() { return activa; }
    public void activar() { activa = true; }
    public void desactivar() { activa = false; }
}

package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class AccesoCuestionario {
    private int idAcceso;
    private final OffsetDateTime fechaHoraIngreso;
    private final String direccionIP;
    private final Cuestionario cuestionario;

    public AccesoCuestionario(int idAcceso, OffsetDateTime fechaHoraIngreso, String direccionIP, Cuestionario cuestionario) {
        this.idAcceso = Dominio.id(idAcceso);
        this.fechaHoraIngreso = Objects.requireNonNull(fechaHoraIngreso, "fechaHoraIngreso");
        this.direccionIP = Dominio.texto(direccionIP, 45, false, "direccionIP");
        this.cuestionario = Objects.requireNonNull(cuestionario, "cuestionario");
    }

    public void asignarId(int id) { if (idAcceso != 0) throw new IllegalStateException("Id ya asignado"); idAcceso = Dominio.positivo(id,"id"); }
    public int getIdAcceso() { return idAcceso; }
    public OffsetDateTime getFechaHoraIngreso() { return fechaHoraIngreso; }
    public String getDireccionIP() { return direccionIP; }
    public Cuestionario getCuestionario() { return cuestionario; }
}

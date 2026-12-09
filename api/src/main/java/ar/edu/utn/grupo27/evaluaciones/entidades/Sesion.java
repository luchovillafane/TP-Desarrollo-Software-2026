package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Sesion {
    private int idSesion;
    private final OffsetDateTime fechaHoraInicio;
    private OffsetDateTime fechaHoraFin;
    private boolean activa;
    private final Consultor consultor;

    public Sesion(int idSesion, OffsetDateTime fechaHoraInicio, OffsetDateTime fechaHoraFin, boolean activa, Consultor consultor) {
        this.idSesion = Dominio.id(idSesion);
        this.fechaHoraInicio = Objects.requireNonNull(fechaHoraInicio, "fechaHoraInicio");
        this.fechaHoraFin = fechaHoraFin;
        this.activa = activa;
        this.consultor = Objects.requireNonNull(consultor, "consultor");
        if (activa != (fechaHoraFin == null) || (fechaHoraFin != null && fechaHoraFin.isBefore(fechaHoraInicio))) throw new IllegalArgumentException("Sesion inconsistente");
    }

    public void asignarId(int id) { if (idSesion != 0) throw new IllegalStateException("Id ya asignado"); idSesion = Dominio.positivo(id,"id"); }
    public int getIdSesion() { return idSesion; }
    public OffsetDateTime getFechaHoraInicio() { return fechaHoraInicio; }
    public OffsetDateTime getFechaHoraFin() { return fechaHoraFin; }
    public boolean isActiva() { return activa; }
    public Consultor getConsultor() { return consultor; }
    public void cerrar() { cerrar(OffsetDateTime.now(ZoneOffset.UTC)); }
    public void cerrar(OffsetDateTime fin) {
        if (!activa) return;
        Objects.requireNonNull(fin);
        if (fin.isBefore(fechaHoraInicio)) throw new IllegalArgumentException("Fin anterior al inicio");
        fechaHoraFin = fin; activa = false;
    }
}

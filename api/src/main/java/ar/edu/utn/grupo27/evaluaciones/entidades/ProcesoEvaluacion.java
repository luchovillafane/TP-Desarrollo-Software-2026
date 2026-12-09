package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ProcesoEvaluacion {
    private int idProcesoEvaluacion;
    private final OffsetDateTime fechaCreacion;
    private final String nombreEvaluacion;
    private final OffsetDateTime fechaInicio;
    private final OffsetDateTime fechaCierre;
    private final EstadoProcesoEvaluacion estado;
    private final String observacion;
    private final Puesto puesto;
    private List<Cuestionario> cuestionarios; // null significa no cargada por el DAO

    public ProcesoEvaluacion(int idProcesoEvaluacion, OffsetDateTime fechaCreacion, String nombreEvaluacion, OffsetDateTime fechaInicio, OffsetDateTime fechaCierre, EstadoProcesoEvaluacion estado, String observacion, Puesto puesto) {
        this.idProcesoEvaluacion = Dominio.id(idProcesoEvaluacion);
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "fechaCreacion");
        this.nombreEvaluacion = Dominio.texto(nombreEvaluacion, 150, true, "nombreEvaluacion");
        this.fechaInicio = fechaInicio;
        this.fechaCierre = fechaCierre;
        this.estado = Objects.requireNonNull(estado, "estado");
        this.observacion = Dominio.texto(observacion, 0, false, "observacion");
        this.puesto = Objects.requireNonNull(puesto, "puesto");
        Dominio.fechas(fechaInicio,fechaCierre);
    }

    public void asignarId(int id) { if (idProcesoEvaluacion != 0) throw new IllegalStateException("Id ya asignado"); idProcesoEvaluacion = Dominio.positivo(id,"id"); }
    public int getIdProcesoEvaluacion() { return idProcesoEvaluacion; }
    public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
    public String getNombreEvaluacion() { return nombreEvaluacion; }
    public OffsetDateTime getFechaInicio() { return fechaInicio; }
    public OffsetDateTime getFechaCierre() { return fechaCierre; }
    public EstadoProcesoEvaluacion getEstado() { return estado; }
    public String getObservacion() { return observacion; }
    public Puesto getPuesto() { return puesto; }
    public List<Cuestionario> getCuestionarios() { return Dominio.cargada(cuestionarios, "cuestionarios"); }
    public void cargarCuestionarios(List<Cuestionario> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getProcesoEvaluacion(),idProcesoEvaluacion,v.getProcesoEvaluacion().getIdProcesoEvaluacion())) throw new IllegalArgumentException("Relacion ajena: cuestionarios");
        this.cuestionarios = copia;
    }
}

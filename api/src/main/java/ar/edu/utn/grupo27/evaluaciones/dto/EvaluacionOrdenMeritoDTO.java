package ar.edu.utn.grupo27.evaluaciones.dto;

import java.time.OffsetDateTime;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class EvaluacionOrdenMeritoDTO {
    private int idProcesoEvaluacion;
    private String nombreEvaluacion;
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaCierre;
    private int cantidadCandidatos;

    public EvaluacionOrdenMeritoDTO() { }

    public EvaluacionOrdenMeritoDTO(int idProcesoEvaluacion,
            String nombreEvaluacion,
            OffsetDateTime fechaInicio,
            OffsetDateTime fechaCierre,
            int cantidadCandidatos) {
        this.idProcesoEvaluacion = idProcesoEvaluacion;
        this.nombreEvaluacion = nombreEvaluacion;
        this.fechaInicio = fechaInicio;
        this.fechaCierre = fechaCierre;
        this.cantidadCandidatos = cantidadCandidatos;
    }

    public int getIdProcesoEvaluacion() { return idProcesoEvaluacion; }
    public void setIdProcesoEvaluacion(int idProcesoEvaluacion) {
        this.idProcesoEvaluacion = idProcesoEvaluacion;
    }

    public String getNombreEvaluacion() { return nombreEvaluacion; }
    public void setNombreEvaluacion(String nombreEvaluacion) {
        this.nombreEvaluacion = nombreEvaluacion;
    }

    public OffsetDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(OffsetDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public OffsetDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(OffsetDateTime fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    public int getCantidadCandidatos() { return cantidadCandidatos; }
    public void setCantidadCandidatos(int cantidadCandidatos) {
        this.cantidadCandidatos = cantidadCandidatos;
    }

}

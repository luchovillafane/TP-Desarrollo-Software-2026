package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import java.time.OffsetDateTime;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class CuestionarioCandidatoDTO {
    private int idCuestionario;
    private EstadoCuestionario estado;
    private int numeroBloqueActual;
    private int cantidadPreguntasPorBloque;
    private OffsetDateTime fechaUltimoAcceso;

    public CuestionarioCandidatoDTO() { }

    public CuestionarioCandidatoDTO(int idCuestionario,
            EstadoCuestionario estado,
            int numeroBloqueActual,
            int cantidadPreguntasPorBloque,
            OffsetDateTime fechaUltimoAcceso) {
        this.idCuestionario = idCuestionario;
        this.estado = estado;
        this.numeroBloqueActual = numeroBloqueActual;
        this.cantidadPreguntasPorBloque = cantidadPreguntasPorBloque;
        this.fechaUltimoAcceso = fechaUltimoAcceso;
    }

    public int getIdCuestionario() { return idCuestionario; }
    public void setIdCuestionario(int idCuestionario) {
        this.idCuestionario = idCuestionario;
    }

    public EstadoCuestionario getEstado() { return estado; }
    public void setEstado(EstadoCuestionario estado) {
        this.estado = estado;
    }

    public int getNumeroBloqueActual() { return numeroBloqueActual; }
    public void setNumeroBloqueActual(int numeroBloqueActual) {
        this.numeroBloqueActual = numeroBloqueActual;
    }

    public int getCantidadPreguntasPorBloque() { return cantidadPreguntasPorBloque; }
    public void setCantidadPreguntasPorBloque(int cantidadPreguntasPorBloque) {
        this.cantidadPreguntasPorBloque = cantidadPreguntasPorBloque;
    }

    public OffsetDateTime getFechaUltimoAcceso() { return fechaUltimoAcceso; }
    public void setFechaUltimoAcceso(OffsetDateTime fechaUltimoAcceso) {
        this.fechaUltimoAcceso = fechaUltimoAcceso;
    }

}

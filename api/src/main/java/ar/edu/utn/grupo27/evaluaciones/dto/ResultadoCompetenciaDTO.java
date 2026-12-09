package ar.edu.utn.grupo27.evaluaciones.dto;

import java.math.BigDecimal;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class ResultadoCompetenciaDTO {
    private String competencia;
    private BigDecimal puntajeRequerido;
    private BigDecimal puntajeObtenido;
    private BigDecimal diferencia;
    private boolean aprobado;

    public ResultadoCompetenciaDTO() { }

    public ResultadoCompetenciaDTO(String competencia,
            BigDecimal puntajeRequerido,
            BigDecimal puntajeObtenido,
            BigDecimal diferencia,
            boolean aprobado) {
        this.competencia = competencia;
        this.puntajeRequerido = puntajeRequerido;
        this.puntajeObtenido = puntajeObtenido;
        this.diferencia = diferencia;
        this.aprobado = aprobado;
    }

    public String getCompetencia() { return competencia; }
    public void setCompetencia(String competencia) {
        this.competencia = competencia;
    }

    public BigDecimal getPuntajeRequerido() { return puntajeRequerido; }
    public void setPuntajeRequerido(BigDecimal puntajeRequerido) {
        this.puntajeRequerido = puntajeRequerido;
    }

    public BigDecimal getPuntajeObtenido() { return puntajeObtenido; }
    public void setPuntajeObtenido(BigDecimal puntajeObtenido) {
        this.puntajeObtenido = puntajeObtenido;
    }

    public BigDecimal getDiferencia() { return diferencia; }
    public void setDiferencia(BigDecimal diferencia) {
        this.diferencia = diferencia;
    }

    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

}

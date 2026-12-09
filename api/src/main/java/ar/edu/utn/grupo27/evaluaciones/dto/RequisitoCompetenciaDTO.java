package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import java.math.BigDecimal;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class RequisitoCompetenciaDTO {
    private String codigoCompetencia;
    private String nombreCompetencia;
    private TipoCompetencia tipo;
    private BigDecimal puntajeMinimo;

    public RequisitoCompetenciaDTO() { }

    public RequisitoCompetenciaDTO(String codigoCompetencia,
            String nombreCompetencia,
            TipoCompetencia tipo,
            BigDecimal puntajeMinimo) {
        this.codigoCompetencia = codigoCompetencia;
        this.nombreCompetencia = nombreCompetencia;
        this.tipo = tipo;
        this.puntajeMinimo = puntajeMinimo;
    }

    public String getCodigoCompetencia() { return codigoCompetencia; }
    public void setCodigoCompetencia(String codigoCompetencia) {
        this.codigoCompetencia = codigoCompetencia;
    }

    public String getNombreCompetencia() { return nombreCompetencia; }
    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }

    public TipoCompetencia getTipo() { return tipo; }
    public void setTipo(TipoCompetencia tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getPuntajeMinimo() { return puntajeMinimo; }
    public void setPuntajeMinimo(BigDecimal puntajeMinimo) {
        this.puntajeMinimo = puntajeMinimo;
    }

}

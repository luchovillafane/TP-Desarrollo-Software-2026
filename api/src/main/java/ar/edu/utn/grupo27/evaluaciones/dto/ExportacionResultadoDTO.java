package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class ExportacionResultadoDTO {
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private TipoDocumento tipoDocumento;
    private String nroDocumento;
    private String codigoCompetencia;
    private BigDecimal resultado;
    private String nombrePuesto;
    private String codigoPuesto;
    private OffsetDateTime fechaFinalizacion;

    public ExportacionResultadoDTO() { }

    public ExportacionResultadoDTO(String nroCandidato,
            String apellido,
            String nombre,
            TipoDocumento tipoDocumento,
            String nroDocumento,
            String codigoCompetencia,
            BigDecimal resultado,
            String nombrePuesto,
            String codigoPuesto,
            OffsetDateTime fechaFinalizacion) {
        this.nroCandidato = nroCandidato;
        this.apellido = apellido;
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.codigoCompetencia = codigoCompetencia;
        this.resultado = resultado;
        this.nombrePuesto = nombrePuesto;
        this.codigoPuesto = codigoPuesto;
        this.fechaFinalizacion = fechaFinalizacion;
    }

    public String getNroCandidato() { return nroCandidato; }
    public void setNroCandidato(String nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public String getCodigoCompetencia() { return codigoCompetencia; }
    public void setCodigoCompetencia(String codigoCompetencia) {
        this.codigoCompetencia = codigoCompetencia;
    }

    public BigDecimal getResultado() { return resultado; }
    public void setResultado(BigDecimal resultado) {
        this.resultado = resultado;
    }

    public String getNombrePuesto() { return nombrePuesto; }
    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public String getCodigoPuesto() { return codigoPuesto; }
    public void setCodigoPuesto(String codigoPuesto) {
        this.codigoPuesto = codigoPuesto;
    }

    public OffsetDateTime getFechaFinalizacion() { return fechaFinalizacion; }
    public void setFechaFinalizacion(OffsetDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

}

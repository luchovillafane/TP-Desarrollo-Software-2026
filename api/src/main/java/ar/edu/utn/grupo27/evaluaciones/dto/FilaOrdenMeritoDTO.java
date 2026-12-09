package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCandidatoOrdenMerito;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class FilaOrdenMeritoDTO {
    private Integer posicion;
    private String apellidoNombre;
    private String documento;
    private TipoDocumento tipoDocumento;
    private String nroDocumento;
    private BigDecimal puntajeTotal;
    private EstadoCandidatoOrdenMerito estado;
    private EstadoCuestionario estadoCuestionario;
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaFinalizacion;
    private OffsetDateTime ultimoAcceso;
    private int cantidadAccesos;
    private int idCuestionario;
    private int idProcesoEvaluacion;
    private String nombreEvaluacion;

    public FilaOrdenMeritoDTO() { }

    public FilaOrdenMeritoDTO(Integer posicion,
            String apellidoNombre,
            String documento,
            TipoDocumento tipoDocumento,
            String nroDocumento,
            BigDecimal puntajeTotal,
            EstadoCandidatoOrdenMerito estado,
            EstadoCuestionario estadoCuestionario,
            OffsetDateTime fechaInicio,
            OffsetDateTime fechaFinalizacion,
            OffsetDateTime ultimoAcceso,
            int cantidadAccesos,
            int idCuestionario,
            int idProcesoEvaluacion,
            String nombreEvaluacion) {
        this.posicion = posicion;
        this.apellidoNombre = apellidoNombre;
        this.documento = documento;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.puntajeTotal = puntajeTotal;
        this.estado = estado;
        this.estadoCuestionario = estadoCuestionario;
        this.fechaInicio = fechaInicio;
        this.fechaFinalizacion = fechaFinalizacion;
        this.ultimoAcceso = ultimoAcceso;
        this.cantidadAccesos = cantidadAccesos;
        this.idCuestionario = idCuestionario;
        this.idProcesoEvaluacion = idProcesoEvaluacion;
        this.nombreEvaluacion = nombreEvaluacion;
    }

    public Integer getPosicion() { return posicion; }
    public void setPosicion(Integer posicion) {
        this.posicion = posicion;
    }

    public String getApellidoNombre() { return apellidoNombre; }
    public void setApellidoNombre(String apellidoNombre) {
        this.apellidoNombre = apellidoNombre;
    }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public BigDecimal getPuntajeTotal() { return puntajeTotal; }
    public void setPuntajeTotal(BigDecimal puntajeTotal) {
        this.puntajeTotal = puntajeTotal;
    }

    public EstadoCandidatoOrdenMerito getEstado() { return estado; }
    public void setEstado(EstadoCandidatoOrdenMerito estado) {
        this.estado = estado;
    }

    public EstadoCuestionario getEstadoCuestionario() { return estadoCuestionario; }
    public void setEstadoCuestionario(EstadoCuestionario estadoCuestionario) {
        this.estadoCuestionario = estadoCuestionario;
    }

    public OffsetDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(OffsetDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public OffsetDateTime getFechaFinalizacion() { return fechaFinalizacion; }
    public void setFechaFinalizacion(OffsetDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

    public OffsetDateTime getUltimoAcceso() { return ultimoAcceso; }
    public void setUltimoAcceso(OffsetDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    public int getCantidadAccesos() { return cantidadAccesos; }
    public void setCantidadAccesos(int cantidadAccesos) {
        this.cantidadAccesos = cantidadAccesos;
    }

    public int getIdCuestionario() { return idCuestionario; }
    public void setIdCuestionario(int idCuestionario) {
        this.idCuestionario = idCuestionario;
    }

    public int getIdProcesoEvaluacion() { return idProcesoEvaluacion; }
    public void setIdProcesoEvaluacion(int idProcesoEvaluacion) {
        this.idProcesoEvaluacion = idProcesoEvaluacion;
    }

    public String getNombreEvaluacion() { return nombreEvaluacion; }
    public void setNombreEvaluacion(String nombreEvaluacion) {
        this.nombreEvaluacion = nombreEvaluacion;
    }

}

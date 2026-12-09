package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PreguntaModificacionDTO {
    private int idPregunta;
    private String codigoCompetencia;
    private String codigoFactor;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private int idOpcionRespuesta;
    private List<ItemPonderacionDTO> ponderaciones;

    public PreguntaModificacionDTO() { }

    public PreguntaModificacionDTO(int idPregunta,
            String codigoCompetencia,
            String codigoFactor,
            String nombre,
            String enunciado,
            String descripcion,
            int idOpcionRespuesta,
            List<ItemPonderacionDTO> ponderaciones) {
        this.idPregunta = idPregunta;
        this.codigoCompetencia = codigoCompetencia;
        this.codigoFactor = codigoFactor;
        this.nombre = nombre;
        this.enunciado = enunciado;
        this.descripcion = descripcion;
        this.idOpcionRespuesta = idOpcionRespuesta;
        setPonderaciones(ponderaciones);
    }

    public int getIdPregunta() { return idPregunta; }
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    public String getCodigoCompetencia() { return codigoCompetencia; }
    public void setCodigoCompetencia(String codigoCompetencia) {
        this.codigoCompetencia = codigoCompetencia;
    }

    public String getCodigoFactor() { return codigoFactor; }
    public void setCodigoFactor(String codigoFactor) {
        this.codigoFactor = codigoFactor;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getIdOpcionRespuesta() { return idOpcionRespuesta; }
    public void setIdOpcionRespuesta(int idOpcionRespuesta) {
        this.idOpcionRespuesta = idOpcionRespuesta;
    }

    public List<ItemPonderacionDTO> getPonderaciones() { return ponderaciones; }
    public void setPonderaciones(List<ItemPonderacionDTO> ponderaciones) {
        this.ponderaciones = ponderaciones == null ? null : Collections.unmodifiableList(new ArrayList<>(ponderaciones));
    }

}

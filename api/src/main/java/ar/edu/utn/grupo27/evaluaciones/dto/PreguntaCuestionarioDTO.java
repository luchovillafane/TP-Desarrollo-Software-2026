package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PreguntaCuestionarioDTO {
    private int idPreguntaCuestionario;
    private String enunciado;
    private int ordenGlobal;
    private int ordenEnBloque;
    private boolean respondida;
    private List<ItemRespuestaDTO> opciones;
    private Integer idItemSeleccionado;

    public PreguntaCuestionarioDTO() { }

    public PreguntaCuestionarioDTO(int idPreguntaCuestionario,
            String enunciado,
            int ordenGlobal,
            int ordenEnBloque,
            boolean respondida,
            List<ItemRespuestaDTO> opciones,
            Integer idItemSeleccionado) {
        this.idPreguntaCuestionario = idPreguntaCuestionario;
        this.enunciado = enunciado;
        this.ordenGlobal = ordenGlobal;
        this.ordenEnBloque = ordenEnBloque;
        this.respondida = respondida;
        setOpciones(opciones);
        this.idItemSeleccionado = idItemSeleccionado;
    }

    public int getIdPreguntaCuestionario() { return idPreguntaCuestionario; }
    public void setIdPreguntaCuestionario(int idPreguntaCuestionario) {
        this.idPreguntaCuestionario = idPreguntaCuestionario;
    }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public int getOrdenGlobal() { return ordenGlobal; }
    public void setOrdenGlobal(int ordenGlobal) {
        this.ordenGlobal = ordenGlobal;
    }

    public int getOrdenEnBloque() { return ordenEnBloque; }
    public void setOrdenEnBloque(int ordenEnBloque) {
        this.ordenEnBloque = ordenEnBloque;
    }

    public boolean isRespondida() { return respondida; }
    public void setRespondida(boolean respondida) {
        this.respondida = respondida;
    }

    public List<ItemRespuestaDTO> getOpciones() { return opciones; }
    public void setOpciones(List<ItemRespuestaDTO> opciones) {
        this.opciones = opciones == null ? null : Collections.unmodifiableList(new ArrayList<>(opciones));
    }

    public Integer getIdItemSeleccionado() { return idItemSeleccionado; }
    public void setIdItemSeleccionado(Integer idItemSeleccionado) {
        this.idItemSeleccionado = idItemSeleccionado;
    }

}
